
package com.bms.theaterservice.repository;
import java.util.List;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bms.theaterservice.entity.Movie;
import com.bms.theaterservice.entity.Show;


public interface ShowRepository extends JpaRepository<Show, Long> {

    Optional<Show> findByDateAndTimeAndScreennoAndTheater_Id(String date,String time,int screenno,Long theaterId);
    
    List<Show> findByTheater_id(Long theaterId);
    
    Optional<Show> findShowById (Long showId);
    
    List<Movie> findByTitleIgnoreCase(String title);
    
    List<Show> findByTheater_IdAndDate(Long theaterId, String date);

    List<Show> findByMovie_TitleIgnoreCaseAndLanguageIgnoreCaseAndDate(String title, String language, String date);

    List<Show> findByTheater_IdAndMovie_TitleIgnoreCase(Long theaterId, String movieTitle);

    List<Show> findByTheater_IdAndScreenno(Long theaterId, int screenno);
    
    Optional<Show> findByTheater_IdAndId(Long theaterid, Long showid);
}
