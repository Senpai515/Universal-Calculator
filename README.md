# UniConvert

UniConvert is a fast, lightweight Universal Unit Converter web application. It features a clean, responsive user interface with dark/light modes, seamless animations, and a local history log. The frontend communicates with a native Java backend using a custom-built, standard-library-only HTTP server.

## Features

- **16 Conversion Categories**: Weight, Length, Temperature, Volume, Area, Speed, Time, Storage, Energy, Pressure, Frequency, Fuel, Angle, Power, Force, and Currency.
- **Responsive Design**: Mobile-friendly layout that works great on any screen size.
- **Theme Support**: Easily toggle between beautifully designed Dark and Light modes.
- **History Tracking**: Automatically saves your recent conversions to local storage so you can reference them later.
- **Lightweight Backend**: Powered entirely by the Java Standard Library (`com.sun.net.httpserver`), requiring no heavy frameworks like Spring or third-party dependencies.

## Tech Stack

- **Frontend**: HTML5, CSS3 (CSS Variables, Flexbox/Grid), Vanilla JavaScript (ES6+ async/await, Fetch API)
- **Backend**: Java 8+ (using standard `HttpServer`)

## How to Run

1. **Compile the Backend Server**  
   Open your terminal in the project directory and compile the Java file:
   ```bash
   javac Main.java
   ```

2. **Start the Backend Server**  
   Run the compiled Java class:
   ```bash
   java Main
   ```
   *The server will start and print `UniConvert backend running on port 8080`.*

3. **Open the Web App**  
   Simply open `index.html` in any modern web browser. You can double-click the file in your file explorer or serve it through a local live server.