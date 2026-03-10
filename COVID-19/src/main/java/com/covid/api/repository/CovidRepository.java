package com.covid.api.repository;
import com.covid.api.model.CovidEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CovidRepository extends JpaRepository<CovidEntry,Long> {

    @Query("SELECT e FROM CovidEntry e ORDER BY e.active DESC LIMIT 5")
    List<CovidEntry> findTop5ByOrderByActiveDesc();

    @Query("SELECT e FROM CovidEntry e ORDER BY e.death DESC LIMIT 5")
    List<CovidEntry> findTop5ByOrderByDeathDesc();

    @Query("SELECT e FROM CovidEntry e ORDER BY e.recovered DESC LIMIT 5")
    List<CovidEntry> findTop5ByOrderByRecoveredDesc();

    @Query("SELECT SUM(e.active) FROM CovidEntry e")
    Long sumActive();

    @Query("SELECT SUM(e.death) FROM CovidEntry e")
    Long sumDeath();

    @Query("SELECT SUM(e.recovered) FROM CovidEntry e")
    Long sumRecovered();

}
