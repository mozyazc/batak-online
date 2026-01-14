package com.mycompany.batakgamebackk;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/start")
public class StartServlet extends HttpServlet {

    static class Req { String playerId; }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Req body = JsonUtil.readJson(req, Req.class);
            if (body == null || body.playerId == null || body.playerId.isBlank()) {
                throw new IllegalArgumentException("playerId gerekli");
            }
            JsonUtil.writeJson(resp, SingleGameService.getInstance().start(body.playerId.trim()));
        } catch (Exception e) {
            resp.setStatus(400);
            JsonUtil.writeJson(resp, Map.of("error", e.getMessage()));
        }
    }
}
