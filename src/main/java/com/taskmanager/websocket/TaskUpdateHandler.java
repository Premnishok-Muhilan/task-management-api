package com.taskmanager.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class TaskUpdateHandler {

    @MessageMapping("/task.update")     // frontend sends to /app/task.update
    @SendTo("/topic/tasks")            // backend broadcasts to /topic/tasks
    public String sendTaskUpdate(@Payload String message) {
        return message;                // simply relays message
    }
}
