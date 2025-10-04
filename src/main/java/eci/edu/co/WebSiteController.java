package eci.edu.co;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

@SpringBootApplication
@RestController
public class WebSiteController {

    @Resource
    private HttpServletRequest request;

    // Estado compartido del tablero en memoria (lista de trazos).  
    private static final List<Stroke> board = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        SpringApplication.run(WebSiteController.class, args);
    }

    @GetMapping("/status")
    public String status() {
        sessionManagement();
        String name = (String) request.getSession().getAttribute("name");
        if (name == null) {
            name = "Anónimo";
        }
        return "{\"status\":\"Greetings from Spring Boot " + name + ". " +
            java.time.LocalDate.now() + ", " +
            java.time.LocalTime.now() +
            ". The server is Running!\"}";
    }

    @GetMapping("/setname")
    public String setName(@RequestParam(value = "name", defaultValue = "Anónimo")
            String name) {
        request.getSession().setAttribute("name", name);
        return String.format("Hello %s!", name);
    }

    /**
     * Asigna un color aleatorio a la sesión del usuario actual (si aún no tiene uno).
     * Retorna un mapa simple {"color":"#RRGGBB"}
     */
    @GetMapping("/assignColor")
    public Map<String, String> assignColor() {
        Object c = request.getSession().getAttribute("color");
        String color;
        if (c == null) {
            color = randomColorHex();
            request.getSession().setAttribute("color", color);
        } else {
            color = c.toString();
        }
        Map<String, String> resp = new HashMap<>();
        resp.put("color", color);
        return resp;
    }

    private String randomColorHex() {
        Random r = new Random();
        int rr = 60 + r.nextInt(196);
        int gg = 60 + r.nextInt(196);
        int bb = 60 + r.nextInt(196);
        return String.format("#%02x%02x%02x", rr, gg, bb);
    }

    @PostMapping("/stroke")
    public ResponseEntity<Void> addStroke(@RequestBody Stroke s) {
        if (s != null) {
            board.add(s);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/board")
    public List<Stroke> getBoard() {
        // Retornar una copia para evitar modificaciones concurrentes durante la serialización al cliente
        synchronized (board) {
            return new ArrayList<>(board);
        }
    }

    @PostMapping("/clear")
    public ResponseEntity<Void> clearBoard() {
        board.clear();
        return ResponseEntity.ok().build();
    }

    public void sessionManagement() {
        System.out.println(request.getSession(true).getId());
    }

    // DTO simple para representar un trazo (stroke)
    public static class Stroke {
        public float x;
        public float y;
        public String color;
        public float size = 6f;
        public boolean pressed = true;

        public Stroke() {}

        public Stroke(float x, float y, String color, float size, boolean pressed) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.size = size;
            this.pressed = pressed;
        }
    }
}