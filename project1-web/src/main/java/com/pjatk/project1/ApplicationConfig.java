package com.pjatk.project1;

import com.pjatk.project1.application.*;
import com.pjatk.project1.application.port.in.commands.UserCommand;
import com.pjatk.project1.application.port.out.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class ApplicationConfig {




    @Bean
    public GenerateChartsService generateChartsService(
            UsersChartPort reportPort,
            ChartGeneratorPort chartPort
    ) {
        return new GenerateChartsService(reportPort, chartPort);
    }

    @Bean
    public UsersQueryService userQueryService(UsersReadPort readPort) {
        return new UsersQueryService(readPort);
    }

    @Bean
    public UserCommandService userCommandService(UserWritePort writePort) {
        return new UserCommandService(writePort);
    }

    @Bean
    public PostsService postQueryService(PostReadPort readPort) {
        return new PostsService(readPort);
    }

    @Bean
    public PostCommandService postCommandService(PostWritePort writePort) {
        return new PostCommandService(writePort);
    }

}
