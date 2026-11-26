package hei.school;

import org.springframework.stereotype.Component;

@Component
public class LoggingSmsSender implements SmsSender {
    @Override
    public void send(String to, String message) {
        System.out.println("[SMS] " + to + " : " + message);
    }
}
