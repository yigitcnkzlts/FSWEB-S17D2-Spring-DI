package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.*;
import com.workintech.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/developers")
public class DeveloperController {

    public Map<Integer, Developer> developers;
    private final Taxable taxable;

    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        developers = new HashMap<>();
    }

    @GetMapping
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable int id) {
        Developer developer = developers.get(id);
        if (developer == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(developer);
    }

    @PostMapping
    public ResponseEntity<Developer> addDeveloper(@RequestBody Developer developer) {
        double netSalary = calculateNetSalary(developer.getSalary(), developer.getExperience());
        Developer newDeveloper = createDeveloper(
                developer.getId(),
                developer.getName(),
                netSalary,
                developer.getExperience()
        );
        developers.put(newDeveloper.getId(), newDeveloper);
        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Developer> updateDeveloper(@PathVariable int id, @RequestBody Developer developer) {
        if (!developers.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        developer.setId(id);
        developers.put(id, developer);
        return ResponseEntity.ok(developer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Developer> deleteDeveloper(@PathVariable int id) {
        Developer removed = developers.remove(id);
        if (removed == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(removed);
    }

    private double calculateNetSalary(double salary, Experience experience) {
        double taxRate = switch (experience) {
            case JUNIOR -> taxable.getSimpleTaxRate();
            case MID -> taxable.getMiddleTaxRate();
            case SENIOR -> taxable.getUpperTaxRate();
        };
        return salary - (salary * taxRate / 100);
    }

    private Developer createDeveloper(int id, String name, double salary, Experience experience) {
        return switch (experience) {
            case JUNIOR -> new JuniorDeveloper(id, name, salary);
            case MID -> new MidDeveloper(id, name, salary);
            case SENIOR -> new SeniorDeveloper(id, name, salary);
        };
    }
}
