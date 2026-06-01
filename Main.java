import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/units", new UnitsHandler());
        server.createContext("/convert", new ConvertHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("UniConvert backend running on port 8080");
    }

    static HashMap<String, String> parseQueryParams(URI uri) {
        HashMap<String, String> map = new HashMap<>();
        String query = uri.getQuery();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length > 1) {
                    map.put(pair[0], pair[1]);
                } else {
                    map.put(pair[0], "");
                }
            }
        }
        return map;
    }

    static HashMap<String, List<String>> buildUnitsRegistry() {
        HashMap<String, List<String>> reg = new HashMap<>();
        reg.put("weight", List.of("gram", "kilogram", "milligram", "pound", "ounce"));
        reg.put("length", List.of("metre", "kilometre", "centimetre", "millimetre", "mile", "yard", "foot", "inch"));
        reg.put("temperature", List.of("celsius", "fahrenheit", "kelvin"));
        reg.put("volume", List.of("millilitre", "litre", "cubic-metre", "gallon", "fluid-ounce"));
        reg.put("area", List.of("square-metre", "square-kilometre", "hectare", "acre", "square-foot"));
        reg.put("speed", List.of("metre-per-second", "kilometre-per-hour", "mile-per-hour", "knot"));
        reg.put("time", List.of("second", "minute", "hour", "day"));
        reg.put("storage", List.of("byte", "kilobyte", "megabyte", "gigabyte", "terabyte"));
        reg.put("energy", List.of("joule", "kilojoule", "calorie", "kilocalorie", "watt-hour", "kilowatt-hour"));
        reg.put("pressure", List.of("pascal", "bar", "psi", "atmosphere"));
        reg.put("frequency", List.of("hertz", "kilohertz", "megahertz", "gigahertz"));
        reg.put("fuel", List.of("litre-per-100km", "mpg"));
        reg.put("angle", List.of("degree", "radian", "gradian"));
        reg.put("power", List.of("watt", "kilowatt", "horsepower"));
        reg.put("force", List.of("newton", "kilonewton", "pound-force"));
        reg.put("currency", List.of("USD", "EUR", "INR", "GBP", "JPY", "AED", "CAD", "AUD", "CNY", "SAR", "SGD", "CHF"));
        return reg;
    }

    static HashMap<String, HashMap<String, Double>> buildFactorsRegistry() {
        HashMap<String, HashMap<String, Double>> reg = new HashMap<>();
        
        HashMap<String, Double> weight = new HashMap<>();
        weight.put("gram", 1.0); weight.put("kilogram", 1000.0); weight.put("milligram", 0.001); weight.put("pound", 453.592); weight.put("ounce", 28.3495);
        reg.put("weight", weight);

        HashMap<String, Double> length = new HashMap<>();
        length.put("metre", 1.0); length.put("kilometre", 1000.0); length.put("centimetre", 0.01); length.put("millimetre", 0.001); length.put("mile", 1609.34); length.put("yard", 0.9144); length.put("foot", 0.3048); length.put("inch", 0.0254);
        reg.put("length", length);

        HashMap<String, Double> volume = new HashMap<>();
        volume.put("millilitre", 1.0); volume.put("litre", 1000.0); volume.put("cubic-metre", 1000000.0); volume.put("gallon", 3785.41); volume.put("fluid-ounce", 29.5735);
        reg.put("volume", volume);

        HashMap<String, Double> area = new HashMap<>();
        area.put("square-metre", 1.0); area.put("square-kilometre", 1000000.0); area.put("hectare", 10000.0); area.put("acre", 4046.86); area.put("square-foot", 0.092903);
        reg.put("area", area);

        HashMap<String, Double> speed = new HashMap<>();
        speed.put("metre-per-second", 1.0); speed.put("kilometre-per-hour", 0.277778); speed.put("mile-per-hour", 0.44704); speed.put("knot", 0.514444);
        reg.put("speed", speed);

        HashMap<String, Double> time = new HashMap<>();
        time.put("second", 1.0); time.put("minute", 60.0); time.put("hour", 3600.0); time.put("day", 86400.0);
        reg.put("time", time);

        HashMap<String, Double> storage = new HashMap<>();
        storage.put("byte", 1.0); storage.put("kilobyte", 1024.0); storage.put("megabyte", 1048576.0); storage.put("gigabyte", 1073741824.0); storage.put("terabyte", 1099511627776.0);
        reg.put("storage", storage);

        HashMap<String, Double> energy = new HashMap<>();
        energy.put("joule", 1.0); energy.put("kilojoule", 1000.0); energy.put("calorie", 4.184); energy.put("kilocalorie", 4184.0); energy.put("watt-hour", 3600.0); energy.put("kilowatt-hour", 3600000.0);
        reg.put("energy", energy);

        HashMap<String, Double> pressure = new HashMap<>();
        pressure.put("pascal", 1.0); pressure.put("bar", 100000.0); pressure.put("psi", 6894.76); pressure.put("atmosphere", 101325.0);
        reg.put("pressure", pressure);

        HashMap<String, Double> frequency = new HashMap<>();
        frequency.put("hertz", 1.0); frequency.put("kilohertz", 1000.0); frequency.put("megahertz", 1000000.0); frequency.put("gigahertz", 1000000000.0);
        reg.put("frequency", frequency);

        HashMap<String, Double> angle = new HashMap<>();
        angle.put("degree", 1.0); angle.put("radian", 57.2958); angle.put("gradian", 0.9);
        reg.put("angle", angle);

        HashMap<String, Double> power = new HashMap<>();
        power.put("watt", 1.0); power.put("kilowatt", 1000.0); power.put("horsepower", 745.7);
        reg.put("power", power);

        HashMap<String, Double> force = new HashMap<>();
        force.put("newton", 1.0); force.put("kilonewton", 1000.0); force.put("pound-force", 4.44822);
        reg.put("force", force);

        return reg;
    }

    static double convertTemperature(double value, String from, String to) {
        double celsius = value;
        if (from.equals("fahrenheit")) celsius = (value - 32) * 5 / 9;
        else if (from.equals("kelvin")) celsius = value - 273.15;

        if (to.equals("fahrenheit")) return (celsius * 9 / 5) + 32;
        if (to.equals("kelvin")) return celsius + 273.15;
        return celsius;
    }

    static final HashMap<String, Double> RATES = new HashMap<>();
    static {
        RATES.put("USD", 1.0); RATES.put("EUR", 0.92); RATES.put("INR", 83.0);
        RATES.put("GBP", 0.79); RATES.put("JPY", 150.0); RATES.put("AED", 3.67);
        RATES.put("CAD", 1.35); RATES.put("AUD", 1.52); RATES.put("CNY", 7.19);
        RATES.put("SAR", 3.75); RATES.put("SGD", 1.34); RATES.put("CHF", 0.88);
    }

    static double convertValue(String category, double value, String fromUnit, String toUnit) {
        if (fromUnit.equals(toUnit)) return value;

        return switch (category) {
            case "temperature" -> convertTemperature(value, fromUnit, toUnit);
            case "currency" -> {
                double inUsd = value / RATES.get(fromUnit);
                yield inUsd * RATES.get(toUnit);
            }
            case "fuel" -> {
                if ((fromUnit.equals("litre-per-100km") && toUnit.equals("mpg")) ||
                    (fromUnit.equals("mpg") && toUnit.equals("litre-per-100km"))) {
                    yield 235.215 / value;
                }
                yield value;
            }
            default -> {
                HashMap<String, Double> factors = buildFactorsRegistry().get(category);
                double baseValue = value * factors.get(fromUnit);
                yield baseValue / factors.get(toUnit);
            }
        };
    }

    static void sendCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Content-Type", "application/json");
    }

    static class UnitsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCorsHeaders(exchange);
            try {
                HashMap<String, String> params = parseQueryParams(exchange.getRequestURI());
                String category = params.get("category");
                List<String> units = buildUnitsRegistry().get(category);

                if (units == null) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }

                String json = "[\"" + String.join("\", \"", units) + "\"]";
                byte[] response = json.getBytes();
                exchange.sendResponseHeaders(200, response.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }
            } catch (NullPointerException | IllegalArgumentException e) {
                exchange.sendResponseHeaders(400, -1);
            }
        }
    }

    static class ConvertHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCorsHeaders(exchange);
            try {
                HashMap<String, String> params = parseQueryParams(exchange.getRequestURI());
                String category = params.get("category");
                double value = Double.parseDouble(params.get("value"));
                String fromUnit = params.get("fromUnit");
                String toUnit = params.get("toUnit");

                double result = convertValue(category, value, fromUnit, toUnit);
                String formattedResult = String.format(Locale.US, "%.8f", result);
                String formula = value + " " + fromUnit + " equals " + formattedResult + " " + toUnit;

                String json = String.format("{\"result\": %s, \"formula\": \"%s\"}", formattedResult, formula);
                byte[] response = json.getBytes();
                exchange.sendResponseHeaders(200, response.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }
            } catch (NullPointerException | IllegalArgumentException e) {
                exchange.sendResponseHeaders(400, -1);
            }
        }
    }
}
