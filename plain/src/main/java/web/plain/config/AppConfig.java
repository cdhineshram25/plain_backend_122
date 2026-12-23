package web.plain.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Lets emails be sent on a background thread so the visitor never waits for the mail server. */
@Configuration
@EnableAsync
public class AppConfig {
}
