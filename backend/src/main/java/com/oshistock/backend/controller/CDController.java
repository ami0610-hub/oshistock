
package com.oshistock.backend.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oshistock.backend.model.CD;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class CDController {

    private final List<CD> cds = List.of(
        new CD(
            1,
            "Album A",
            "Artist A",
            LocalDate.of(2025, 1, 15),
            "Standard Edition",
            "http://localhost:5173/images/album-a.png"
        ),
        new CD(
            2,
            "Album A",
            "Artist A",
            LocalDate.of(2025, 1, 15),
            "Limited Edition",
            "https://placehold.co/300x300/png?text=Album+A+Limited"
        ),
        new CD(
            3,
            "Album B",
            "Artist B",
            LocalDate.of(2025, 3, 20),
            "Standard Edition",
            "http://localhost:5173/images/album-b.png"
        )
    );

    @GetMapping("/cds")
    public List<CD> getAllCDs() {
        return cds;
    }
}
