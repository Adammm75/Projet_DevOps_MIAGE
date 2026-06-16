package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.TimetableSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimetableSlotRepository extends JpaRepository<TimetableSlot, Long> {

    @Query("SELECT ts FROM TimetableSlot ts WHERE ts.classe.id = :classeId ORDER BY ts.jourSemaine ASC, ts.heureDebut ASC")
    List<TimetableSlot> findByClasseIdOrderByJourSemaineAscHeureDebutAsc(@Param("classeId") Long classeId);

    @Query("SELECT ts FROM TimetableSlot ts WHERE ts.classe.id IN :classeIds ORDER BY ts.jourSemaine ASC, ts.heureDebut ASC")
    List<TimetableSlot> findByClasseIdInOrderByJourSemaineAscHeureDebutAsc(@Param("classeIds") List<Long> classeIds);

    @Query("SELECT ts FROM TimetableSlot ts WHERE ts.teacher.id = :teacherId ORDER BY ts.jourSemaine ASC, ts.heureDebut ASC")
    List<TimetableSlot> findByTeacherId(@Param("teacherId") Long teacherId);
}
