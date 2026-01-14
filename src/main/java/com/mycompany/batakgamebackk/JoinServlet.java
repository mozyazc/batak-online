package com.mycompany.batakgamebackk;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/join")
public class JoinServlet extends HttpServlet {

    static class Req { String playerId; String name; }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Req body = JsonUtil.readJson(req, Req.class);
            String requestedPid = body == null ? null : body.playerId;
            String name = body == null ? null : body.name;

            Map<String, Object> out = SingleGameService.getInstance().joinOrGetSeat(requestedPid, name);
            JsonUtil.writeJson(resp, out);
        } catch (Exception e) {
            resp.setStatus(400);
            JsonUtil.writeJson(resp, Map.of("error", e.getMessage()));
        }
    }
}
