package com.bms.theaterservice.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bms.theaterservice.entity.Show;
import com.bms.theaterservice.entity.Theater;
import com.bms.theaterservice.repository.ShowRepository;
import com.bms.theaterservice.repository.TheaterRepository;

// Read-only list endpoints used by the CineBook frontend.
@RestController
@RequestMapping("/cinebook")
public class CineBookController {

    @Autowired
    private TheaterRepository theaterRepository;

    @Autowired
    private ShowRepository showRepository;

    @GetMapping("/theaters")
    public List<Map<String, Object>> theaters() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Theater t : theaterRepository.findAll()) {
            out.add(theaterMap(t));
        }
        return out;
    }

    @GetMapping("/shows")
    public List<Map<String, Object>> shows() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Show s : showRepository.findAll()) {
            out.add(showMap(s));
        }
        return out;
    }

    @GetMapping("/shows/search")
    public List<Map<String, Object>> search(@RequestParam String movieName,
            @RequestParam String language, @RequestParam String date) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Show s : showRepository.findByMovie_TitleIgnoreCaseAndLanguageIgnoreCaseAndDate(movieName, language, date)) {
            out.add(showMap(s));
        }
        return out;
    }

    private Map<String, Object> theaterMap(Theater t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("name", t.getName());
        m.put("city", t.getCity());
        m.put("address", t.getAddress());
        m.put("phone", t.getPhone());
        m.put("mail", t.getMail());
        m.put("totalscreens", t.getTotalscreens());
        m.put("status", t.getStatus());
        m.put("description", t.getDescription());
        return m;
    }

    private Map<String, Object> showMap(Show s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("title", s.getTitle());
        m.put("language", s.getLanguage());
        m.put("date", s.getDate());
        m.put("time", s.getTime());
        m.put("screenno", s.getScreenno());
        m.put("price", s.getPrice());
        m.put("capacity", s.getCapacity());
        m.put("duration", s.getDuration());
        m.put("status", s.getStatus());
        m.put("movieId", s.getMovie() == null ? null : s.getMovie().getId());
        m.put("theaterId", s.getTheater() == null ? null : s.getTheater().getId());
        m.put("theaterName", s.getTheater() == null ? null : s.getTheater().getName());
        m.put("city", s.getTheater() == null ? null : s.getTheater().getCity());
        return m;
    }
}