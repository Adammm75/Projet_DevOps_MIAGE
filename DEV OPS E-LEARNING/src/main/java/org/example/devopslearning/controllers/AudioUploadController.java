package org.example.devopslearning.controllers;

import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.CourseResource;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.CourseResourceRepositoryy;
import org.example.devopslearning.services.GladiaTranscriptionService;
import org.example.devopslearning.services.OpenAISummarizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.file.Files;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/audio")
public class AudioUploadController {

    private final CoursRepository courseRepository;
    private final CourseResourceRepositoryy resourceRepository;
    private final GladiaTranscriptionService gladiaService;
    private final OpenAISummarizationService summarizationService;

    public AudioUploadController(CoursRepository courseRepository,
                                 CourseResourceRepositoryy resourceRepository,
                                 GladiaTranscriptionService gladiaService,
                                 OpenAISummarizationService summarizationService) {
        this.courseRepository = courseRepository;
        this.resourceRepository = resourceRepository;
        this.gladiaService = gladiaService;
        this.summarizationService = summarizationService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadAudio(
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam("file") MultipartFile file) {

        File tempFile = null;

        try {
            // 🔹 1. Récupération du cours
            Cours course = courseRepository.findById(courseId).orElseGet(() -> {
                Cours c = new Cours();
                c.setTitle("Cours auto-créé " + courseId);
                return courseRepository.save(c);
            });

            // 🔹 2. Sauvegarde temporaire du fichier
            tempFile = File.createTempFile("audio_", ".mp3");
            file.transferTo(tempFile);

            // 🔹 3. Envoi à Gladia
            var gladiaResponse = gladiaService.sendAudioForTranscription(tempFile);
            String transcript = gladiaService.extractTranscript(gladiaResponse);

            // 🔹 4. Vérification que la transcription n'est pas vide
            if (transcript == null || transcript.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Transcription vide — audio non reconnu, silencieux ou langue non détectée"));
            }

            // 🔹 5. Résumé OpenAI
            String aiResponse = summarizationService.summarize(transcript);

            // 🔹 6. Vérification que OpenAI a bien retourné du JSON
            JsonNode aiJson;
            try {
                aiJson = new ObjectMapper().readTree(aiResponse);
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body(
                        Map.of("error", "Réponse OpenAI invalide : " + aiResponse));
            }

            String summary      = aiJson.get("summary").asText();
            String titleFromAi  = aiJson.get("title").asText();
            String keywords     = aiJson.get("keywords").toString();

            // 🔹 7. Insertion en base
            CourseResource r = new CourseResource();
            r.setCourse(course);
            r.setType("AUDIO");
            r.setTitle(title);
            r.setTranscript(transcript);
            r.setSummary(summary);
            r.setKeywords(keywords);

            resourceRepository.save(r);

            log.info("CourseResource saved id={}", r.getId());

            return ResponseEntity.ok(Map.of(
                    "message",    "Audio traité et sauvegardé",
                    "resourceId", r.getId(),
                    "summary",    summary,
                    "transcript", transcript,
                    "keywords",   keywords));

        } catch (Exception e) {
            log.error("Erreur traitement audio courseId={}", courseId, e);
            return ResponseEntity.internalServerError().body(
                    Map.of("error", e.getMessage()));
        } finally {
            // 🔹 Nettoyage du fichier temporaire dans tous les cas
            if (tempFile != null) {
                try { Files.deleteIfExists(tempFile.toPath()); } catch (Exception ignored) {}
            }
        }
    }
}