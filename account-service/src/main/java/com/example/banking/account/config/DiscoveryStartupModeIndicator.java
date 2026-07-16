package com.example.banking.account.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!standalone")
public class DiscoveryStartupModeIndicator implements StartupModeIndicator {
    @Override
    public String mode() {
        return "discovery";
    }
}
