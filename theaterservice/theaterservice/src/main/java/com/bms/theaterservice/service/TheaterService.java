package com.bms.theaterservice.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.bms.theaterservice.dto.createTheaterDto;
import com.bms.theaterservice.entity.Theater;
import com.bms.theaterservice.exception.TheaterAlreadyExistWithContactException;
import com.bms.theaterservice.exception.TheaterNotFoundException;
import com.bms.theaterservice.repository.TheaterRepository;
import com.bms.theaterservice.dto.ResponseStructure;
import com.bms.theaterservice.dto.UpdateTheaterDto;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepository;

    public ResponseEntity<ResponseStructure<Theater>> createTheaterAccount(createTheaterDto createTheaterDto) throws TheaterAlreadyExistWithContactException {

        Optional<Theater> theaterOptional = theaterRepository.findByPhone(createTheaterDto.getPhone());

        if (theaterOptional.isPresent()) {
            throw new TheaterAlreadyExistWithContactException();
        }

        Theater newTheater = new Theater();

        newTheater.setName(createTheaterDto.getName());
        newTheater.setAddress(createTheaterDto.getAddress());
        newTheater.setCity(createTheaterDto.getCity());
        newTheater.setPhone(createTheaterDto.getPhone());
        newTheater.setDescription(createTheaterDto.getDescription());
        newTheater.setTotalscreens(createTheaterDto.getTotalscreens());
        newTheater.setStatus("CLOSED");
        newTheater.setMail(createTheaterDto.getMail());

        Theater savedTheater = theaterRepository.save(newTheater);

        ResponseStructure<Theater> responseStructure = new ResponseStructure<Theater>();

        responseStructure.setStatuscode(HttpStatus.CREATED.value());
        responseStructure.setMessage("NEW THEATER CREATED SUCCESSFULLY");
        responseStructure.setData(savedTheater);

        return new ResponseEntity<ResponseStructure<Theater>>( responseStructure, HttpStatus.CREATED);
    }
    
//    findByid
    public ResponseEntity<ResponseStructure<Theater>> getTheaterById(Long id) {

        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() ->new TheaterNotFoundException());

        ResponseStructure<Theater> responseStructure = new ResponseStructure<>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("THEATER FOUND SUCCESSFULLY");
        responseStructure.setData(theater);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }
    
 // delete theater

    public ResponseEntity<ResponseStructure<String>> deleteTheater(Long id) {

        Optional<Theater> theaterOptional = theaterRepository.findById(id);

        if (theaterOptional.isEmpty()) {
        	throw new TheaterNotFoundException();
        }

        theaterRepository.delete(theaterOptional.get());

        ResponseStructure<String> responseStructure = new ResponseStructure<String>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("THEATER DELETED SUCCESSFULLY");
        responseStructure.setData("Theater ID: " + id);

        return new ResponseEntity<ResponseStructure<String>>(responseStructure, HttpStatus.OK);
    }

// update theater
    public Theater updateTheaterAccount(Long theaterId, UpdateTheaterDto dto) {

        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        theater.setName(dto.getName());
        theater.setDescription(dto.getDescription());
        theater.setCity(dto.getCity());
        theater.setPhone(dto.getPhone());
        theater.setMail(dto.getMail());
        theater.setTotalscreens(dto.getTotalScreens());
        theater.setStatus(dto.getStatus());

        return theaterRepository.save(theater);
    }
 }
    
