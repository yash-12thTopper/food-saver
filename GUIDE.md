# Food Saver Android App Testing Guide

## Section 1 - What You Will Need

1. You need a Windows, Mac, or Linux computer.
2. You need an Android phone with Android 8.0 or newer. To check this, open Settings on your phone, tap About Phone, then look for Android Version.
3. You need a USB cable that can transfer files. Some USB cables only charge the phone, and those will not work for installing the app from your computer.
4. You need an internet connection so the computer can download Android Studio and the app files it needs.
5. You need the food-saver project files on your computer. This is the folder that contains the backend, frontend, and android folders.

## Section 2 - Install Android Studio

1. Open a web browser on your computer.
2. Go to https://developer.android.com/studio.
3. Click the download button for Android Studio.
4. Run the installer after the download finishes.
5. Accept the default settings during installation.
6. Open Android Studio after it installs.
7. Let Android Studio download the extra setup files it asks for. This may take 10 to 20 minutes depending on your internet speed.
8. Wait until you see the Welcome to Android Studio screen. When you see that screen, Android Studio is ready.

## Section 3 - Open the Project

1. On the Welcome to Android Studio screen, click Open. Do not click New Project.
2. Find the folder where you saved the food-saver project.
3. Open the android subfolder inside the food-saver project folder.
4. Click OK.
5. If Android Studio asks you to Trust the project, click Trust Project.
6. Wait while Android Studio loads the project and downloads the app files it needs. Watch the loading bar at the bottom of the window.
7. Do not press the Play button until the loading bar at the bottom has finished.

## Section 4 - Enable Developer Mode on Your Phone

1. Open the Settings app on your phone.
2. Scroll down and tap About Phone.
3. Find the line called Build Number. On some phones, Build Number is inside a menu called Software Information.
4. Tap Build Number seven times in a row.
5. After the fourth or fifth tap, your phone may show a countdown message.
6. After the seventh tap, your phone should say You are now a developer.
7. Go back to the main Settings screen.
8. Find the new menu called Developer Options. On some phones, this is inside a menu called System or Additional Settings.
9. Tap Developer Options.
10. Make sure the main switch at the top of Developer Options is turned on.
11. Find USB Debugging. USB Debugging is the setting that lets your computer install and start an app on your phone.
12. Turn USB Debugging on.
13. When a warning message appears, tap OK.

## Section 5 - Connect Your Phone to the Computer

1. Plug your phone into the computer using the USB cable.
2. Look at your phone screen for a USB connection message.
3. Choose File Transfer. On some phones this is called MTP or Transfer Files. MTP is another name for file transfer mode.
4. Do not choose Charge Only, because the computer cannot install the app in that mode.
5. Look for a message on your phone that asks Allow USB debugging.
6. Tap Allow.
7. If you see a checkbox that says Always allow from this computer, turn it on so you do not have to approve the same computer again.
8. In Android Studio, look near the top of the window for the device dropdown.
9. The dropdown should show your phone name, such as Samsung Galaxy A52.
10. If the dropdown still says No Devices, unplug the phone, plug it in again, choose File Transfer again, and tap Allow again if your phone asks.

## Section 6 - Find Your Computer's IP Address

1. Your IP address is the number that identifies your computer on your Wi-Fi network.
2. Your phone needs this number because the phone and the computer are separate devices.
3. Make sure your phone and your computer are connected to the same Wi-Fi network.
4. If you are using Windows, press the Windows key, type cmd, and press Enter.
5. On Windows, a black window called Command Prompt will open.
6. On Windows, type `ipconfig` and press Enter.
7. On Windows, find the section called Wireless LAN adapter Wi-Fi.
8. On Windows, find the line called IPv4 Address. It will look like `192.168.1.45`. Write this number down.
9. If you are using Mac, click the Apple menu in the top-left corner.
10. On Mac, click System Settings. On older Macs, this may be called System Preferences.
11. On Mac, click Network, click Wi-Fi, then click Details.
12. On Mac, write down the number next to IP Address. It will look like `192.168.1.45`.
13. If you are using Linux, open the Terminal app. Terminal is the text window where you type commands.
14. On Linux, type `hostname -I` and press Enter.
15. On Linux, write down the first number shown. It will look like `192.168.1.45`.

## Section 7 - Update the App With Your Computer's IP Address

1. In Android Studio, look at the file browser on the left side of the window.
2. Open android, then app, then src, then main, then java, then com, then foodsaver, then app, then network.
3. Open the file called RetrofitClient.kt.
4. Find the line that says `var BASE_URL = "http://10.0.2.2:8080/"`.
5. Replace `10.0.2.2` with the IP address you wrote down in Section 6.
6. For example, if your IP address is `192.168.1.45`, change the line to `var BASE_URL = "http://192.168.1.45:8080/"`.
7. Save the file. Press Ctrl+S on Windows or Linux, or Cmd+S on Mac.
8. In the file browser, open android, then app, then src, then main, then res, then xml.
9. Open the file called network_security_config.xml.
10. Find the line that contains `192.168.0.0`.
11. Replace `192.168.0.0` with the same IP address you wrote down in Section 6.
12. Save the file.
13. Leave `10.0.2.2` in the file if you also want the app to work in the Android emulator later. The emulator is a test phone that runs on your computer.

## Section 8 - Start the Backend Server

1. The backend server is the part of this project that receives registrations, logins, food posts, and food accept requests.
2. The Android app needs the backend server to be running before the app can work.
3. Open a terminal or command window on your computer.
4. On Windows, press the Windows key, type cmd, and press Enter.
5. On Mac, press Cmd+Space, type Terminal, and press Enter.
6. On Linux, open your Terminal app.
7. Go to the backend folder inside this project. The command `cd` means change folder.
8. If the project is on your Desktop in a folder called food-saver, type `cd Desktop/food-saver/backend` and press Enter.
9. On Windows, type `mvnw.cmd spring-boot:run` and press Enter.
10. On Mac or Linux, type `./mvnw spring-boot:run` and press Enter.
11. Wait until you see a line that says something like `Started FoodsaverBackendApplication in X seconds`.
12. Keep this window open. If you close it, the backend server stops.
13. Make sure MySQL is running. MySQL is the database program where the app data is saved.
14. Make sure the database called `food_waste_db` exists.
15. If you do not know whether MySQL is running or whether the database exists, ask the person who set up the backend or read the backend README file.

## Section 9 - Build and Install the App

1. Go back to Android Studio.
2. Make sure your phone is selected in the device dropdown near the top of the window.
3. Click the green Play button in the toolbar.
4. You can also press Shift+F10 on Windows or Linux.
5. You can also press Ctrl+R on Mac.
6. Wait while Android Studio builds the app. Building means turning the project files into an app your phone can run.
7. The first build may take 1 to 3 minutes.
8. After the build finishes, Android Studio will install the app on your phone.
9. Watch your phone. The Food Saver app should open automatically.
10. If your phone asks Do you want to install this app, tap Install.

## Section 10 - Test the App

1. Start with Test 1: Register as a Hotel.
2. On the home screen, tap I am a Hotel / Donor.
3. Enter your name, phone number, password, and address.
4. Tap Use My Location.
5. If your phone asks for location permission, allow it.
6. If location does not work, type latitude `18.5204` and longitude `73.8567` into the manual fields.
7. Tap Create Account.
8. You should see a message saying the account was created.
9. Continue with Test 2: Log in as the Hotel.
10. Enter the phone number and password you just registered with.
11. Tap Log In.
12. You should see the Post Food screen.
13. Continue with Test 3: Post Food.
14. Enter a food type, such as Rice.
15. Enter a food description.
16. Enter a quantity, such as 20 portions.
17. Pick a pickup deadline.
18. Tap Post Food.
19. You should see a message saying the food was posted.
20. Continue with Test 4: Register as an NGO.
21. Tap the logout button in the top-right corner.
22. On the home screen, tap I am an NGO.
23. Register with a different phone number from the hotel account.
24. Continue with Test 5: Log in as the NGO and accept food.
25. Log in with the NGO account.
26. You should see the food post from Test 3 as a card.
27. Tap Accept.
28. The card should disappear.
29. You should see a message saying the food was accepted.
30. If something does not work, check that the backend server window from Section 8 is still open.
31. If something does not work, check that your phone and computer are on the same Wi-Fi network.
32. If something does not work, check that the IP address in RetrofitClient.kt matches the number from Section 6.
33. If the NGO food list looks empty, pull down on the list to refresh it.

## Section 11 - Stopping and Restarting

1. To stop the backend server, go to the terminal or command window from Section 8.
2. Press Ctrl+C.
3. To restart the backend server, repeat Section 8.
4. To reinstall the app after making changes, repeat Section 9.
5. Android Studio will replace the old version on your phone automatically.
6. To uninstall the app from your phone, long-press the Food Saver app icon.
7. Tap Uninstall.
