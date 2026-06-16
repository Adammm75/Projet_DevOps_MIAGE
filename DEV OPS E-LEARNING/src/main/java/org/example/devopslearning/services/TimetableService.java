package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableService {

    private static final List<String> JOURS_ORDRE = List.of(
            "LUNDI", "MARDI", "MERCREDI", "JEUDI", "VENDREDI", "SAMEDI"
    );

    private final TimetableSlotRepository timetableSlotRepository;
    private final AcademicClassRepository academicClassRepository;
    private final CoursRepository coursRepository;
    private final UserRepository userRepository;
    private final InscriptionsClassRepository inscriptionsClassRepository;
    private final TeacherClassRepository teacherClassRepository;

    // =========================================================
    // STUDENT — emploi du temps de sa classe
    // =========================================================

    public Map<String, List<TimetableSlot>> getScheduleForStudent(Long studentId) {
        List<InscriptionsClass> inscriptions = inscriptionsClassRepository.findByEtudiantId(studentId);
        if (inscriptions.isEmpty()) return Collections.emptyMap();

        Long classeId = inscriptions.get(0).getClasse().getId();
        List<TimetableSlot> slots =
                timetableSlotRepository.findByClasseIdOrderByJourSemaineAscHeureDebutAsc(classeId);

        return groupByJour(slots);
    }

    // =========================================================
    // TEACHER — emploi du temps de ses classes
    // =========================================================

    public Map<String, List<TimetableSlot>> getScheduleForTeacher(Long teacherId) {
        List<Long> classeIds = teacherClassRepository.findByTeacherId(teacherId)
                .stream().map(tc -> tc.getClasse().getId()).collect(Collectors.toList());

        if (classeIds.isEmpty()) return Collections.emptyMap();

        List<TimetableSlot> slots =
                timetableSlotRepository.findByClasseIdInOrderByJourSemaineAscHeureDebutAsc(classeIds);

        return groupByJour(slots);
    }

    // =========================================================
    // ADMIN — tous les emplois du temps
    // =========================================================

    public List<TimetableSlot> getAll() {
        return timetableSlotRepository.findAll(
                org.springframework.data.domain.Sort.by("jourSemaine", "heureDebut"));
    }

    public List<TimetableSlot> getByClasse(Long classeId) {
        return timetableSlotRepository.findByClasseIdOrderByJourSemaineAscHeureDebutAsc(classeId);
    }

    public TimetableSlot getById(Long id) {
        return timetableSlotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Créneau introuvable : " + id));
    }

    @Transactional
    public TimetableSlot create(Long classeId, Long coursId, Long teacherId,
                                String jourSemaine, LocalTime heureDebut, LocalTime heureFin,
                                String salle, String typeSeance, LocalDate dateDebut, LocalDate dateFin) {

        TimetableSlot slot = new TimetableSlot();
        slot.setClasse(academicClassRepository.findById(classeId)
                .orElseThrow(() -> new IllegalArgumentException("Classe introuvable")));
        slot.setCours(coursRepository.findById(coursId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable")));
        if (teacherId != null) {
            slot.setTeacher(userRepository.findById(teacherId).orElse(null));
        }
        slot.setJourSemaine(jourSemaine.toUpperCase());
        slot.setHeureDebut(heureDebut);
        slot.setHeureFin(heureFin);
        slot.setSalle(salle);
        slot.setTypeSeance(typeSeance != null ? typeSeance : "CM");
        slot.setDateDebut(dateDebut);
        slot.setDateFin(dateFin);
        return timetableSlotRepository.save(slot);
    }

    @Transactional
    public TimetableSlot update(Long id, Long classeId, Long coursId, Long teacherId,
                                String jourSemaine, LocalTime heureDebut, LocalTime heureFin,
                                String salle, String typeSeance, LocalDate dateDebut, LocalDate dateFin) {

        TimetableSlot slot = getById(id);
        slot.setClasse(academicClassRepository.findById(classeId)
                .orElseThrow(() -> new IllegalArgumentException("Classe introuvable")));
        slot.setCours(coursRepository.findById(coursId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable")));
        slot.setTeacher(teacherId != null ? userRepository.findById(teacherId).orElse(null) : null);
        slot.setJourSemaine(jourSemaine.toUpperCase());
        slot.setHeureDebut(heureDebut);
        slot.setHeureFin(heureFin);
        slot.setSalle(salle);
        slot.setTypeSeance(typeSeance != null ? typeSeance : "CM");
        slot.setDateDebut(dateDebut);
        slot.setDateFin(dateFin);
        return timetableSlotRepository.save(slot);
    }

    @Transactional
    public void delete(Long id) {
        timetableSlotRepository.deleteById(id);
    }

    // =========================================================
    // HELPERS
    // =========================================================

    public List<String> getJoursOrdre() {
        return JOURS_ORDRE;
    }

    private Map<String, List<TimetableSlot>> groupByJour(List<TimetableSlot> slots) {
        Map<String, List<TimetableSlot>> map = new LinkedHashMap<>();
        for (String jour : JOURS_ORDRE) {
            map.put(jour, new ArrayList<>());
        }
        for (TimetableSlot slot : slots) {
            map.computeIfAbsent(slot.getJourSemaine(), k -> new ArrayList<>()).add(slot);
        }
        map.entrySet().removeIf(e -> e.getValue().isEmpty());
        return map;
    }
}
