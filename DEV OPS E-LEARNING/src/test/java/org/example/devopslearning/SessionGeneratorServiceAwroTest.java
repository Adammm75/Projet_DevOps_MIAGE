package org.example.devopslearning;

import org.example.devopslearning.dto.NewsArticle;
import org.example.devopslearning.dto.WeatherResult;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.SessionType;
import org.example.devopslearning.enums.WeatherCondition;
import org.example.devopslearning.repositories.ChapterRepository;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.example.devopslearning.services.GoogleCalendarEventService;
import org.example.devopslearning.services.NewsApiService;
import org.example.devopslearning.services.PriorityScoreService;
import org.example.devopslearning.services.SessionGeneratorService;
import org.example.devopslearning.services.SpacedRepetitionService;
import org.example.devopslearning.services.WeatherService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessionGeneratorServiceAwroTest {

    @Test
    void shouldCallWeatherOnceAndNewsOnlyForWorkSessions() {
        CoursRepository coursRepository = mock(CoursRepository.class);
        ChapterRepository chapterRepository = mock(ChapterRepository.class);
        StudySessionRepository studySessionRepository = mock(StudySessionRepository.class);
        PriorityScoreService priorityScoreService = mock(PriorityScoreService.class);
        SpacedRepetitionService spacedRepetitionService = mock(SpacedRepetitionService.class);
        GoogleCalendarEventService googleCalendarEventService = mock(GoogleCalendarEventService.class);
        WeatherService weatherService = mock(WeatherService.class);
        NewsApiService newsApiService = mock(NewsApiService.class);

        SessionGeneratorService service = new SessionGeneratorService(
                coursRepository,
                chapterRepository,
                studySessionRepository,
                priorityScoreService,
                spacedRepetitionService,
                googleCalendarEventService,
                weatherService,
                newsApiService
        );

        User student = new User();
        student.setId(1L);

        Cours course = new Cours();
        course.setId(10L);
        course.setTitle("DevOps");
        course.setCode("DEVOPS");

        Chapter workChapter = chapter(101L, course, "Spring Boot REST", 1);
        Chapter revisionChapter = chapter(102L, course, "SQL revision", 2);
        Chapter microChapter = chapter(103L, course, "Git basics", 3);

        when(coursRepository.findCoursesForStudent(1L)).thenReturn(List.of(course));
        when(chapterRepository.findByCourseIdOrderByOrdreAsc(10L))
                .thenReturn(List.of(workChapter, revisionChapter, microChapter));
        when(priorityScoreService.compute(student, workChapter)).thenReturn(0.9);
        when(priorityScoreService.compute(student, revisionChapter)).thenReturn(0.6);
        when(priorityScoreService.compute(student, microChapter)).thenReturn(0.2);
        when(spacedRepetitionService.shouldReviseNow(any(), any())).thenReturn(false);
        when(weatherService.getWeatherResult()).thenReturn(new WeatherResult(
                "Bibliotheque",
                CollaborationPlaceMode.CAMPUS,
                0.92,
                WeatherCondition.SUNNY,
                20.0,
                1.0
        ));
        when(newsApiService.findBestArticle("Spring Boot REST"))
                .thenReturn(Optional.of(new NewsArticle(
                        "Spring Boot REST API",
                        "https://example.com/spring-rest",
                        "Tech News",
                        0.95
                )));
        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(googleCalendarEventService).createMissingCalendarEventsForStudent(student);

        List<StudySession> sessions = service.generateSessions(student, 5);

        assertEquals(3, sessions.size());
        assertEquals(SessionType.WORK, sessions.get(0).getType());
        assertEquals(90, sessions.get(0).getDurationMinutes());
        assertEquals(SessionType.REVISION, sessions.get(1).getType());
        assertEquals(45, sessions.get(1).getDurationMinutes());
        assertEquals(SessionType.MICRO, sessions.get(2).getType());
        assertEquals(20, sessions.get(2).getDurationMinutes());
        assertEquals(CollaborationPlaceMode.CAMPUS, sessions.get(0).getPlaceMode());
        assertEquals("Bibliotheque", sessions.get(0).getLocation());
        assertNotNull(sessions.get(0).getNewsArticleTitle());

        verify(weatherService, times(1)).getWeatherResult();
        verify(newsApiService, times(1)).findBestArticle("Spring Boot REST");
        verify(newsApiService, never()).findBestArticle("SQL revision");
        verify(newsApiService, never()).findBestArticle("Git basics");
        verify(studySessionRepository, times(3)).save(any(StudySession.class));
    }

    private Chapter chapter(Long id, Cours course, String title, int order) {
        Chapter chapter = new Chapter();
        chapter.setId(id);
        chapter.setCourse(course);
        chapter.setTitle(title);
        chapter.setOrdre(order);
        chapter.setCoefficient(0.5);
        return chapter;
    }
}
