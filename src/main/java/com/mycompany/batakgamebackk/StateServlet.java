package com.mycompany.batakgamebackk;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/state")
public class StateServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String playerId = req.getParameter("playerId");
            if (playerId == null || playerId.isBlank()) {
                throw new IllegalArgumentException("playerId gerekli");
            }
            JsonUtil.writeJson(resp, SingleGameService.getInstance().stateFor(playerId.trim()));
        } catch (Exception e) {
            resp.setStatus(400);
            JsonUtil.writeJson(resp, Map.of("error", e.getMessage()));
        }
    }
}
