# Agent Prompt: food-saver App Improvement

You are working on a food-saver web application with a Spring Boot backend and a static HTML frontend.
A technical assessment has already been completed. You have read-only access to the existing codebase.
Your job is to make meaningful, working improvements across the full stack. Follow the phases below in order.
Do not skip phases. Commit or stage changes after each phase.

---

## CONTEXT

The app allows hotels/donors to post surplus food, and NGOs to view and accept available food posts.
The current state:
- The backend is a working Spring Boot + MySQL REST API, but it has critical security issues, missing CORS
  on one controller, no service layer, raw string statuses, and no validation.
- The frontend is a broken standalone prototype: its JavaScript is in a file loaded as CSS
  (CSSfile_APP.css), it references missing files (style.css, script.js, JSfile_APP.js), and it uses
  only localStorage — it never talks to the backend.
- The frontend and backend are completely disconnected.

---

## PHASE 1 — Fix the Frontend File Structure

Goal: Make the frontend load without browser errors.

1. Rename `frontend/CSSfile_APP.css` → `frontend/js/app.js`. This file contains JavaScript, not CSS.
2. Create `frontend/css/style.css` with a clean, minimal stylesheet:
   - Use CSS variables for a color palette (primary green, secondary white, accent orange).
   - Style the body, buttons, forms, inputs, nav/header, card components, and a basic responsive grid.
   - Make the UI look like a real app — clean, readable, mobile-friendly.
3. In `frontend/HTMLfile_APP.html`:
   - Remove the `<link>` to `CSSfile_APP.css`.
   - Add `<link rel="stylesheet" href="css/style.css">`.
   - Remove any `<script>` tags referencing `script.js` or `JSfile_APP.js` (these files don't exist).
   - Add `<script src="js/app.js" defer></script>` at the bottom of `<body>`.
   - Fix the Google Maps script tag: replace `YOUR_API_KEY` with a clear placeholder comment
     `<!-- TODO: Replace with actual Google Maps API key -->` and make the Maps integration
     gracefully degrade (show a text address if Maps fails to load).
   - Fix any mojibake characters (ðŸ, âœ, etc.) — replace with the correct UTF-8 equivalents
     (emojis, checkmarks, etc.) or plain ASCII alternatives.
   - Add `<meta charset="UTF-8">` if not already present.

---

## PHASE 2 — Rewrite the Frontend to Use the Real Backend API

Goal: Replace all localStorage logic with actual HTTP calls to the Spring backend.

The backend runs at `http://localhost:8080`. Create a config constant at the top of `js/app.js`:

```js
const API_BASE = 'http://localhost:8080';
```

Rewrite the following flows to call the backend instead of localStorage:

**Registration (Hotel / NGO):**
- On form submit, POST to `/users/register` with JSON body matching the User entity:
  `{ name, phone, password, role, address, latitude, longitude }`
- On success (HTTP 200), show a success message and redirect to login view.
- On failure (network error or non-200), show a clear error message in the UI.

**Login:**
- POST to `/users/login` with `{ phone, password }`.
- On success, the response contains `{ status: "success", userId, role }`.
- Store `userId` and `role` in `sessionStorage` (not localStorage — sessions should not persist
  across browser closes for security).
- Redirect to the appropriate dashboard based on role (hotel → food upload panel,
  NGO → available food panel).

**Hotel: Post Food:**
- On form submit, POST to `/food/add` with JSON body matching FoodPost:
  `{ foodType, foodDescription, quantity, pickupDeadline, donorId }`
- `donorId` should be the `userId` stored in sessionStorage.
- On success, clear the form and show a confirmation message.

**NGO: View Available Food:**
- On dashboard load, GET `/food/available`.
- Render each food post as a card showing: foodType, foodDescription, quantity, pickupDeadline,
  and an "Accept" button.
- If the array is empty, show a friendly "No food available right now" message.

**NGO: Accept Food:**
- On "Accept" button click, PUT to `/food/accept/{id}`.
- On success, remove that card from the UI or mark it as accepted.

**Logout:**
- Clear sessionStorage and redirect to the home/role-selection view.

**General frontend rules:**
- Show a loading spinner or disabled state on buttons while any fetch is in-flight.
- Catch all fetch errors and show human-readable messages (e.g. "Could not connect to server.
  Is the backend running?").
- Do NOT use any frontend framework — keep it vanilla JS as the project currently is.

---

## PHASE 3 — Backend: Add a Service Layer

Goal: Remove direct repository calls from controllers and introduce a proper service layer.

1. Create `backend/src/main/java/com/foodsaver/foodsaver_backend/service/UserService.java`:
   - Inject `UserRepository`.
   - Move all business logic out of `UserController` into this service:
     - `register(User user)` → saves user, returns saved entity.
     - `login(String phone, String password)` → looks up by phone, validates password,
       returns Optional containing the user if valid.
     - `findAll()` → returns all users.

2. Create `backend/src/main/java/com/foodsaver/foodsaver_backend/service/FoodPostService.java`:
   - Inject `FoodPostRepository`.
   - Move all business logic out of `FoodPostController`:
     - `addPost(FoodPost post)` → sets status to AVAILABLE if null, saves, returns saved entity.
     - `getAllPosts()` → returns all posts.
     - `getAvailablePosts()` → returns posts with status AVAILABLE.
     - `acceptPost(Long id)` → returns Optional\<FoodPost\>; if found, sets status to PICKED and saves.

3. Update `UserController` and `FoodPostController` to inject and delegate to their respective
   services. Controllers should contain zero business logic after this change.

---

## PHASE 4 — Backend: Critical Security and Correctness Fixes

Goal: Fix the most dangerous issues identified in the assessment.

**4a. Hash passwords:**

Add `spring-boot-starter-security` to `pom.xml` but disable the auto-configured security filter
chain — you only want the `BCryptPasswordEncoder` bean, not full HTTP security. Add this config class:

```java
@Configuration
public class SecurityConfig {
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .csrf(csrf -> csrf.disable());
        return http.build();
    }
}
```

- In `UserService.register()`, hash the password before saving:
  `user.setPassword(passwordEncoder.encode(user.getPassword()));`
- In `UserService.login()`, use `passwordEncoder.matches(rawPassword, storedHash)` instead of
  direct string comparison.

**4b. Remove password from API responses:**
- Add `@JsonIgnore` (from `com.fasterxml.jackson.annotation`) to the `password` field in
  `User.java`. This ensures the password hash is never sent over the wire in any response,
  including `GET /users/all`.

**4c. Add CORS to FoodPostController:**
- Add `@CrossOrigin(origins = "*")` to `FoodPostController` to match `UserController`.
  This is needed for the frontend to call food endpoints from the browser.

**4d. Fix null return on missing food post:**
- In `FoodPostService.acceptPost()`, return `Optional.empty()` if not found.
- In `FoodPostController`, handle the Optional: return `ResponseEntity.notFound().build()`
  if empty, or `ResponseEntity.ok(post)` if present.

**4e. Add a duplicate phone check on registration:**
- In `UserRepository`, add: `Optional<User> findByPhone(String phone);`
- In `UserService.register()`, check if phone already exists before saving. If it does,
  throw a custom `DuplicatePhoneException` (create this as a simple RuntimeException subclass).
- In `UserController`, catch this exception and return HTTP 409 Conflict with a message body.

---

## PHASE 5 — Backend: Use an Enum for FoodPost Status

Goal: Replace raw status strings with a proper Java enum to prevent invalid states.

1. Create `backend/src/main/java/com/foodsaver/foodsaver_backend/model/FoodStatus.java`:

```java
public enum FoodStatus {
    AVAILABLE, PICKED
}
```

2. In `FoodPost.java`, change the `status` field from `String` to `FoodStatus`.
   Add `@Enumerated(EnumType.STRING)` to the field so it stores as a readable string in MySQL.

3. Update `FoodPostRepository`: change the query method to use the enum:
   `List<FoodPost> findByStatus(FoodStatus status);`

4. Update all usages in `FoodPostService` to use `FoodStatus.AVAILABLE` and `FoodStatus.PICKED`.

5. In `FoodPostService.addPost()`, set the default:
   `if (post.getStatus() == null) post.setStatus(FoodStatus.AVAILABLE);`

---

## PHASE 6 — Backend: Move Credentials Out of Source

Goal: Stop committing database credentials to the repository.

1. In `backend/src/main/resources/application.properties`, replace the hardcoded password with
   a placeholder using Spring's environment variable syntax:

```
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/food_waste_db}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:changeme_local_default}
```

2. Create `backend/.env.example` with:

```
DB_URL=jdbc:mysql://localhost:3306/food_waste_db
DB_USERNAME=root
DB_PASSWORD=your_password_here
```

3. Add `backend/.env` to `.gitignore` (create a root `.gitignore` if one does not exist).

4. Update `backend/README.md` (create it if it doesn't exist) with a "Getting Started" section
   explaining that developers must copy `.env.example` to `.env` and fill in their credentials.

---

## PHASE 7 — Write Meaningful Tests

Goal: Add tests that verify real behavior, not just that the context loads.

In `FoodsaverBackendApplicationTests.java` or new test files, add:

**UserService tests (unit, mock the repository):**
- `register_savesHashedPassword` — verify the saved password is NOT equal to the raw input.
- `login_returnsEmptyOptional_whenPasswordWrong` — wrong password returns empty.
- `login_returnsUser_whenCredentialsCorrect` — correct credentials return the user.
- `register_throwsDuplicatePhoneException_whenPhoneExists` — duplicate phone is rejected.

**FoodPostService tests (unit, mock the repository):**
- `addPost_setsStatusToAvailable_whenStatusIsNull` — null status defaults to AVAILABLE.
- `acceptPost_returnsEmpty_whenIdNotFound` — missing ID returns empty Optional.
- `acceptPost_setsStatusToPicked_whenFound` — found post gets status PICKED.

Use `@ExtendWith(MockitoExtension.class)`, `@Mock` for repositories, and `@InjectMocks` for
services. Do not use `@SpringBootTest` for unit tests.

---

## COMPLETION CHECKLIST

Before finishing, verify:

- [ ] `frontend/CSSfile_APP.css` no longer exists; JS is in `frontend/js/app.js`.
- [ ] `frontend/css/style.css` exists and the page renders with real styles.
- [ ] The HTML loads in a browser with zero 404 errors in the console.
- [ ] Registration form POSTs to `/users/register` and shows a success/error message.
- [ ] Login POSTs to `/users/login`, stores session data, and redirects to the correct dashboard.
- [ ] NGO dashboard calls `GET /food/available` on load.
- [ ] Accept button calls `PUT /food/accept/{id}`.
- [ ] Passwords are stored as bcrypt hashes in the database (verify by inspecting a row).
- [ ] `GET /users/all` does NOT include the password field in the JSON response.
- [ ] `PUT /food/accept/99999` returns HTTP 404, not null.
- [ ] Registering twice with the same phone returns HTTP 409.
- [ ] `FoodPost.status` is a `FoodStatus` enum, stored as a string in MySQL.
- [ ] `application.properties` contains no hardcoded password.
- [ ] All new service unit tests pass.
- [ ] The app end-to-end flow works: register → login → post food (hotel) → view and accept food (NGO).
