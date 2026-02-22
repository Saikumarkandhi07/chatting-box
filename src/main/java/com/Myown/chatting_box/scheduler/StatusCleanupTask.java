package com.Myown.chatting_box.scheduler;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.Myown.chatting_box.entity.Status;
import com.Myown.chatting_box.repository.StatusRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class StatusCleanupTask {

    private final StatusRepository statusRepository;

    // ⏰ Runs every hour
    @Scheduled(cron = "0 0 * * * *")
    public void deleteExpired() {

        List<Status> expired =
                statusRepository.findByExpiresAtBefore(LocalDateTime.now());

        for (Status status : expired) {

            if (status.getImageUrl() != null) {

                String filePath = System.getProperty("user.dir")
                        + status.getImageUrl();

                try {
                    Files.deleteIfExists(Paths.get(filePath));
                } catch (Exception e) {
                    System.out.println("Failed to delete file: " + filePath);
                }
            }
        }

        statusRepository.deleteAll(expired);

        System.out.println("Expired statuses cleaned at " + LocalDateTime.now());
    }
}
