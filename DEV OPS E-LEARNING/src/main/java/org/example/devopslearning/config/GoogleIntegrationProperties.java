package org.example.devopslearning.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "isms.google")
public class GoogleIntegrationProperties {

    private boolean calendarEnabled = false;

    private boolean mapsEnabled = false;

    private String clientId;

    private String clientSecret;

    private String redirectUri = "http://localhost:8080/student/collaboration/google/callback";

    private String mapsApiKey;

    private String defaultCampusAddress = "Université d'Orléans, Orléans, France";

    private int eventReminderMinutes = 30;

    public boolean calendarReady() {
        return calendarEnabled
                && clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank()
                && redirectUri != null && !redirectUri.isBlank();
    }

    public boolean mapsReady() {
        return mapsEnabled
                && mapsApiKey != null && !mapsApiKey.isBlank();
    }
}