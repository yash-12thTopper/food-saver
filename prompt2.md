# Agent Prompt 2: Android App + Device Testing Guide

You are continuing work on the food-saver project. A previous agent has already improved the Spring Boot
backend and cleaned up the HTML frontend prototype. Your job in this prompt is two things:

1. Create a real Android app that connects to the Spring Boot backend and can be installed on a
   physical Android device.
2. Write a plain-English guide (GUIDE.md) that a non-technical person can follow to build, install,
   and test the app on their phone.

Read the existing project structure carefully before writing any code. Do not delete or break anything
the previous agent produced. The HTML frontend can be left as-is — it is a prototype and is no longer
the focus.

---

## PART A — Build the Android App

### A1. Scaffold the Android Project

Create a new Android project at `android/` in the repo root with the following settings:
- Package name: `com.foodsaver.app`
- Minimum SDK: API 26 (Android 8.0 Oreo)
- Language: Kotlin
- Build system: Gradle with Kotlin DSL (`build.gradle.kts`)
- Activity style: Single `MainActivity` using the Navigation Component — no separate Activity per screen.
- Do NOT use Jetpack Compose. Use XML layouts with View Binding.

Add the following to `android/app/build.gradle.kts` under `dependencies`:

```kotlin
// Networking
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// ViewModel + LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
implementation("androidx.activity:activity-ktx:1.8.2")

// Navigation Component
implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

// Location (for registration)
implementation("com.google.android.gms:play-services-location:21.1.0")
```

Enable View Binding inside the `android { }` block:

```kotlin
buildFeatures {
    viewBinding = true
}
```

Add to `android/app/src/main/AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
```

Because the Spring Boot backend serves plain HTTP (not HTTPS), Android will block requests by default.
Create `android/app/src/main/res/xml/network_security_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="false">10.0.2.2</domain>
        <domain includeSubdomains="false">192.168.0.0</domain>
    </domain-config>
    <base-config cleartextTrafficPermitted="false"/>
</network-security-config>
```

Note: `10.0.2.2` is the Android emulator's alias for the host machine's localhost. When testing on a
real device, the user will need the host machine's LAN IP address instead. The GUIDE.md you write in
Part B must explain this clearly.

Reference the config in `AndroidManifest.xml` inside the `<application>` tag:

```xml
android:networkSecurityConfig="@xml/network_security_config"
```

Create `android/app/src/main/res/values/strings.xml` and define:
- `app_name` = "Food Saver"

Create `android/app/src/main/res/values/colors.xml` and define a color scheme:
- `colorPrimary` = #2E7D32 (dark green)
- `colorPrimaryVariant` = #1B5E20
- `colorSecondary` = #FF6F00 (amber)
- `colorBackground` = #F5F5F5
- `colorSurface` = #FFFFFF
- `colorOnPrimary` = #FFFFFF
- `colorOnSecondary` = #000000

---

### A2. Network Layer

Create the package `com.foodsaver.app.network`.

**RetrofitClient.kt** — reads the server IP from a companion object constant so it can be changed
in one place:

```kotlin
object RetrofitClient {
    var BASE_URL = "http://10.0.2.2:8080/"

    val instance: ApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}
```

**ApiService.kt**:

```kotlin
interface ApiService {
    @POST("users/register")
    suspend fun register(@Body user: RegisterRequest): Response<UserResponse>

    @POST("users/login")
    suspend fun login(@Body credentials: LoginRequest): Response<LoginResponse>

    @POST("food/add")
    suspend fun addFoodPost(@Body post: FoodPostRequest): Response<FoodPostResponse>

    @GET("food/available")
    suspend fun getAvailableFoodPosts(): Response<List<FoodPostResponse>>

    @PUT("food/accept/{id}")
    suspend fun acceptFoodPost(@Path("id") id: Long): Response<FoodPostResponse>
}
```

Create the package `com.foodsaver.app.model` and add these data classes:

```kotlin
data class RegisterRequest(
    val name: String,
    val phone: String,
    val password: String,
    val role: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

data class LoginRequest(val phone: String, val password: String)

data class LoginResponse(val status: String, val userId: Long, val role: String)

data class UserResponse(
    val id: Long,
    val name: String,
    val phone: String,
    val role: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

data class FoodPostRequest(
    val foodType: String,
    val foodDescription: String,
    val quantity: String,
    val pickupDeadline: String,
    val donorId: Long
)

data class FoodPostResponse(
    val id: Long,
    val foodType: String,
    val foodDescription: String,
    val quantity: String,
    val pickupDeadline: String,
    val status: String,
    val donorId: Long
)
```

Create `SessionManager.kt` in `com.foodsaver.app.util`:

```kotlin
class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("food_saver_prefs", Context.MODE_PRIVATE)

    fun saveSession(userId: Long, role: String) {
        prefs.edit()
            .putLong("userId", userId)
            .putString("role", role)
            .apply()
    }

    fun getUserId(): Long = prefs.getLong("userId", -1L)
    fun getRole(): String? = prefs.getString("role", null)
    fun isLoggedIn(): Boolean = getUserId() != -1L

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
```

---

### A3. Screens

Create each screen as a Fragment + ViewModel + XML layout. All network calls go in the ViewModel using
`viewModelScope.launch`. Fragments only observe LiveData and update the UI.

---

**Screen 1 — RoleSelectionFragment**

Layout (`fragment_role_selection.xml`):
- App logo or name centered at the top.
- A subtitle: "Fighting food waste, one meal at a time."
- Two large buttons stacked vertically:
  - "I am a Hotel / Donor"
  - "I am an NGO"
- A "Log in to existing account" text link at the bottom.

Behavior:
- When the fragment starts, check `SessionManager.isLoggedIn()`. If true, navigate immediately
  to the correct dashboard without showing this screen.
- Tapping either button navigates to RegisterFragment, passing the role as a string argument.
- Tapping the log-in link navigates to LoginFragment.

---

**Screen 2 — RegisterFragment**

Layout (`fragment_register.xml`):
- A back arrow in the top-left returning to RoleSelectionFragment.
- A heading: "Create Account".
- A non-editable role badge showing the role passed from the previous screen (e.g. "Hotel" or "NGO").
- Input fields: Full Name, Phone Number, Password (masked), Address.
- A "Use My Location" button that requests location permission at runtime and auto-fills latitude and
  longitude using `FusedLocationProviderClient`. If permission is denied, show two manual input fields
  for latitude and longitude instead.
- A "Create Account" submit button.
- A "Already have an account? Log in" link.

Behavior:
- Validate that no field is empty before submitting.
- While the request is in-flight, disable the button and show a spinner.
- On HTTP 200, show a success Snackbar and navigate to LoginFragment.
- On HTTP 409, show: "A account with this phone number already exists."
- On IOException, show: "Could not reach the server. Make sure the backend is running."
- On any other error, show: "Registration failed. Please try again."

---

**Screen 3 — LoginFragment**

Layout (`fragment_login.xml`):
- A heading: "Welcome Back".
- Input fields: Phone Number, Password (masked).
- A "Log In" button.
- A "New here? Create an account" link navigating back to RoleSelectionFragment.

Behavior:
- While in-flight, disable the button and show a spinner.
- On success, call `SessionManager.saveSession(userId, role)`, then navigate to
  `HotelDashboardFragment` if role is "HOTEL", or `NgoDashboardFragment` if role is "NGO".
- On HTTP 401 or a `status != "success"` response, show: "Incorrect phone number or password."
- On IOException, show: "Could not reach the server."

---

**Screen 4 — HotelDashboardFragment**

Layout (`fragment_hotel_dashboard.xml`):
- A Toolbar with the title "Post Food" and a logout icon on the right.
- Input fields: Food Type, Food Description, Quantity, Pickup Deadline.
- For Pickup Deadline, show a button that opens a `DatePickerDialog` and populates a text field with
  the selected date in `YYYY-MM-DD` format.
- A "Post Food" submit button.

Behavior:
- Validate that no field is empty before submitting.
- Set `donorId` from `SessionManager.getUserId()`.
- On success, clear all fields and show a Snackbar: "Food posted! An NGO will be notified."
- On failure, show the appropriate error message.
- Logout: call `SessionManager.clearSession()` and navigate to RoleSelectionFragment, clearing
  the back stack so the user cannot press Back to return to the dashboard.

---

**Screen 5 — NgoDashboardFragment**

Layout (`fragment_ngo_dashboard.xml`):
- A Toolbar with the title "Available Food" and a logout icon on the right.
- A `SwipeRefreshLayout` wrapping a `RecyclerView`.
- An empty state `TextView` ("No food available right now. Pull down to refresh.") shown when
  the list is empty.

RecyclerView item layout (`item_food_post.xml`):
- Food Type as a bold heading.
- Food Description as body text.
- Quantity and Pickup Deadline on a single line.
- An "Accept" button on the right side of the card.

Behavior:
- On fragment start, call `GET /food/available` and populate the list.
- Pull-to-refresh re-calls the endpoint.
- Tapping "Accept" calls `PUT /food/accept/{id}`. On success, remove that item from the list
  and show a Snackbar: "Food accepted! Please arrange pickup."
- Logout: same behavior as HotelDashboardFragment.

---

### A4. Navigation Graph

Create `android/app/src/main/res/navigation/nav_graph.xml`:
- Start destination: `RoleSelectionFragment`
- Destinations: RoleSelection, Register (with `role: String` argument), Login, HotelDashboard, NgoDashboard
- Actions:
  - RoleSelection → Register (pass role)
  - RoleSelection → Login
  - Register → Login
  - Login → HotelDashboard
  - Login → NgoDashboard
  - HotelDashboard → RoleSelection (logout, pop entire back stack)
  - NgoDashboard → RoleSelection (logout, pop entire back stack)

In `MainActivity`, set up the `NavController` from the `NavHostFragment` defined in
`activity_main.xml`. The activity layout should be a single `FragmentContainerView` filling the screen.

---

### A5. Final Android Checks

Before moving to Part B, verify:
- The project syncs in Gradle without errors.
- All imports resolve.
- There are no hardcoded server IPs anywhere except `RetrofitClient.kt`.
- The `network_security_config.xml` is referenced in `AndroidManifest.xml`.
- View Binding is enabled and used in every Fragment (no `findViewById` calls).

---

## PART B — Write the Testing Guide

After the Android project is complete, create a file at `GUIDE.md` in the repo root. This file must be
written entirely in plain English. Assume the reader has never used a terminal, never installed developer
tools, and has never put an app on a phone manually. Every step must be a numbered instruction with no
jargon left unexplained.

The guide must cover all of the sections below.

---

### Section 1 — What You Will Need

List everything the user needs before starting:
- A Windows, Mac, or Linux computer.
- An Android phone (Android 8.0 or newer). Explain how to check the Android version:
  Settings → About Phone → Android Version.
- A USB cable that can transfer data (not a charge-only cable).
- An internet connection for downloading tools.
- The food-saver project files (this repository).

---

### Section 2 — Install Android Studio

Explain that Android Studio is the tool used to build and install the app.

Steps:
1. Go to https://developer.android.com/studio and click the download button.
2. Run the installer. Accept all default settings.
3. When Android Studio opens for the first time, it will download additional components. Let it finish.
   This may take 10–20 minutes depending on internet speed.
4. When the "Welcome to Android Studio" screen appears, the installation is complete.

---

### Section 3 — Open the Project

1. In Android Studio, click "Open" (not "New Project").
2. Navigate to the folder where you downloaded this project, then open the `android/` subfolder.
3. Click OK. Android Studio will spend a few minutes downloading dependencies. Wait for the
   loading bar at the bottom of the screen to finish before doing anything else.
4. If a pop-up asks to "Trust the project", click "Trust Project".

---

### Section 4 — Enable Developer Mode on Your Phone

Explain that Android phones have a hidden developer menu that must be unlocked to install apps from
a computer.

Steps:
1. Open the **Settings** app on your phone.
2. Scroll down and tap **About Phone**.
3. Find the line that says **Build Number**. (On some phones this is inside a "Software Information"
   menu.)
4. Tap **Build Number** seven times in a row. After the fourth or fifth tap you will see a countdown
   message. After the seventh tap you will see "You are now a developer!"
5. Go back to the main Settings screen. A new menu called **Developer Options** will now appear
   (sometimes inside a "System" or "Additional Settings" menu — it varies by phone brand).
6. Tap **Developer Options** and make sure the toggle at the top is turned **ON**.
7. Scroll down and find **USB Debugging**. Turn it **ON**.
8. A warning message will appear. Tap **OK** to confirm.

---

### Section 5 — Connect Your Phone to the Computer

1. Plug your phone into the computer using the USB cable.
2. Your phone will show a notification or pop-up asking what type of USB connection to use.
   Select **File Transfer** (sometimes called "MTP" or "Transfer Files"). Do NOT select
   "Charge Only" — the computer cannot communicate with the phone in that mode.
3. A pop-up will appear on your phone asking: **"Allow USB debugging?"**. Tap **Allow**.
   If you see a checkbox that says "Always allow from this computer", tick it so you do not
   need to confirm every time.
4. In Android Studio, look at the toolbar near the top of the window. There is a dropdown menu
   that previously said "No Devices". It should now show your phone's name (for example,
   "Samsung Galaxy A52"). If it still says "No Devices", try unplugging and re-plugging the cable,
   then repeat step 2 and 3.

---

### Section 6 — Find Your Computer's IP Address (Required for Real Device Testing)

Explain that when testing on a real phone (not an emulator), the phone needs to know the address of
the computer running the backend server, because they are two separate devices on the same Wi-Fi
network.

**Important:** Both your phone and your computer must be connected to the **same Wi-Fi network** for
this to work.

**On Windows:**
1. Press the Windows key, type `cmd`, and press Enter. A black window (Command Prompt) will open.
2. Type `ipconfig` and press Enter.
3. Look for a section called "Wireless LAN adapter Wi-Fi". Under it, find the line that says
   **IPv4 Address**. It will look something like `192.168.1.45`. Write this number down.

**On Mac:**
1. Click the Apple menu (top-left), then click **System Settings** (or System Preferences on older Macs).
2. Click **Network**, then click **Wi-Fi**, then click **Details**.
3. The number next to **IP Address** is what you need. It will look like `192.168.1.45`. Write it down.

**On Linux:**
1. Open a Terminal.
2. Type `hostname -I` and press Enter.
3. The first number shown is your IP address.

---

### Section 7 — Update the App With Your Computer's IP Address

Because you are installing on a real phone (not an emulator), you need to tell the app where your
backend server is running.

1. In Android Studio, use the file browser on the left side to navigate to:
   `android` → `app` → `src` → `main` → `java` → `com` → `foodsaver` → `app` → `network`
2. Open the file called `RetrofitClient.kt`.
3. Find the line that says:
   ```
   var BASE_URL = "http://10.0.2.2:8080/"
   ```
4. Replace `10.0.2.2` with the IP address you wrote down in Section 6. For example, if your
   IP address is `192.168.1.45`, change the line to:
   ```
   var BASE_URL = "http://192.168.1.45:8080/"
   ```
5. Save the file (press Ctrl+S on Windows/Linux or Cmd+S on Mac).

Also update the network security config so Android allows connections to your IP address:
1. Navigate to: `android` → `app` → `src` → `main` → `res` → `xml` → `network_security_config.xml`
2. Find the line with `192.168.0.0` and replace it with your actual IP address from Section 6.
3. Save the file.

---

### Section 8 — Start the Backend Server

The app needs the backend server to be running on your computer before the app can do anything.

1. Open a terminal or command prompt on your computer.
   - **Windows**: Press the Windows key, type `cmd`, press Enter.
   - **Mac**: Press Cmd+Space, type `Terminal`, press Enter.
   - **Linux**: Open your Terminal application.
2. Navigate to the `backend` folder inside this project. For example, if the project is on your
   Desktop in a folder called `food-saver`, type:
   ```
   cd Desktop/food-saver/backend
   ```
   Then press Enter.
3. Type the following command and press Enter:
   ```
   ./mvnw spring-boot:run
   ```
   On Windows, use:
   ```
   mvnw.cmd spring-boot:run
   ```
4. Wait until you see a line that says something like:
   `Started FoodsaverBackendApplication in X seconds`
   The server is now running. **Do not close this window** — the server stops if you close it.
5. Make sure your MySQL database is also running and that the `food_waste_db` database exists.
   If you are not sure, ask your database administrator or refer to the backend README.

---

### Section 9 — Build and Install the App

1. In Android Studio, make sure your phone is selected in the device dropdown in the toolbar
   (it should show your phone's name).
2. Click the green **Play button** (▶) in the toolbar, or press **Shift+F10** on Windows/Linux
   or **Ctrl+R** on Mac.
3. Android Studio will compile the app (this takes 1–3 minutes the first time) and then
   automatically install and launch it on your phone.
4. Watch your phone — the Food Saver app will open automatically when installation is complete.
5. If a pop-up on your phone asks **"Do you want to install this app?"**, tap **Install**.

---

### Section 10 — Test the App

Walk through the following steps to confirm everything is working end to end.

**Test 1 — Register as a Hotel:**
1. On the home screen, tap **"I am a Hotel / Donor"**.
2. Fill in your name, phone number, a password, and your address.
3. Tap **"Use My Location"** and allow location permission if prompted — or type in any
   latitude and longitude manually (for example: latitude `18.5204`, longitude `73.8567`).
4. Tap **"Create Account"**. You should see a green message saying the account was created.

**Test 2 — Log in as the Hotel:**
1. You will be taken to the login screen. Enter the phone number and password you just registered with.
2. Tap **"Log In"**. You should land on the "Post Food" screen.

**Test 3 — Post Food:**
1. Fill in the food type (e.g. "Rice"), a description, a quantity (e.g. "20 portions"),
   and a pickup deadline.
2. Tap **"Post Food"**. You should see a confirmation message.

**Test 4 — Register as an NGO (use a different phone number):**
1. Tap the logout button (top-right corner).
2. On the home screen, tap **"I am an NGO"**.
3. Register with a different phone number.

**Test 5 — Log in as the NGO and Accept Food:**
1. Log in with the NGO account.
2. You should see the food post from Test 3 appear as a card.
3. Tap **"Accept"**. The card should disappear and a confirmation message should appear.

**If something does not work**, check:
- Is the backend server still running in the terminal? (Look for the window from Section 8.)
- Is your phone on the same Wi-Fi network as your computer?
- Did you update the IP address in `RetrofitClient.kt` as described in Section 7?
- Try pulling down on the NGO food list screen to refresh it.

---

### Section 11 — Stopping and Restarting

**To stop the backend server:** Go to the terminal window from Section 8 and press `Ctrl+C`.

**To restart the backend server:** Repeat the steps in Section 8.

**To reinstall the app after making changes:** Repeat Section 9. Android Studio will
replace the old version on your phone automatically.

**To uninstall the app from your phone:** Long-press the Food Saver app icon and select Uninstall,
just like any other app.

---

End of GUIDE.md.

---

## COMPLETION CHECKLIST

Before finishing, verify all of the following:

- [ ] `android/` folder exists at the repo root and the project opens in Android Studio without errors.
- [ ] The project syncs with Gradle successfully (no red error messages in the sync output).
- [ ] `RetrofitClient.kt` exists and `BASE_URL` is defined in one place only.
- [ ] All five screens exist as Fragments with matching ViewModels and XML layouts.
- [ ] `nav_graph.xml` connects all screens correctly with the right arguments.
- [ ] `AndroidManifest.xml` has INTERNET and LOCATION permissions.
- [ ] `network_security_config.xml` exists and is referenced in `AndroidManifest.xml`.
- [ ] View Binding is enabled and there are no `findViewById` calls in any Fragment.
- [ ] `SessionManager.kt` exists and is used for login/logout state.
- [ ] `GUIDE.md` exists in the repo root.
- [ ] `GUIDE.md` covers all 11 sections with numbered steps.
- [ ] `GUIDE.md` contains no unexplained technical jargon.
- [ ] `GUIDE.md` explains the IP address change step clearly with an example.
- [ ] The existing backend and HTML frontend files are untouched.
