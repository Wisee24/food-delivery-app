package mk.ukim.finki.fooddeliverybackend.web.controllers;

import jakarta.validation.Valid;
import mk.ukim.finki.fooddeliverybackend.dto.domain.CreateDishDto;
import mk.ukim.finki.fooddeliverybackend.dto.domain.DisplayDishDetailsDto;
import mk.ukim.finki.fooddeliverybackend.dto.domain.DisplayDishDto;
import mk.ukim.finki.fooddeliverybackend.dto.domain.DisplayOrderDto;
import mk.ukim.finki.fooddeliverybackend.model.domain.User;
import mk.ukim.finki.fooddeliverybackend.model.exceptions.DishNotFoundException;
import mk.ukim.finki.fooddeliverybackend.service.application.DishApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    private final DishApplicationService dishApplicationService;

    public DishController(
            DishApplicationService dishApplicationService
    ) {
        this.dishApplicationService = dishApplicationService;
    }

    @GetMapping
    public ResponseEntity<List<DisplayDishDto>> findAll() {
        return ResponseEntity.ok(dishApplicationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisplayDishDto> findById(@PathVariable Long id) {
        return dishApplicationService
                .findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new DishNotFoundException(id));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<DisplayDishDetailsDto> findByIdWithDetails(@PathVariable Long id) {
        return dishApplicationService
                .findByIdWithDetails(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new DishNotFoundException(id));
    }

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/add")
    public ResponseEntity<DisplayDishDto> save(@Valid @RequestBody CreateDishDto createMenuItemDto) {
        return ResponseEntity.ok(dishApplicationService.save(createMenuItemDto));
    }

    @PutMapping("/{id}/edit")
    public ResponseEntity<DisplayDishDto> update(@PathVariable Long id, @Valid @RequestBody CreateDishDto createMenuItemDto) {
        return dishApplicationService
                .update(id, createMenuItemDto)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new DishNotFoundException(id));
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<DisplayDishDto> deleteById(@PathVariable Long id) {
        return dishApplicationService
                .deleteById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new DishNotFoundException(id));
    }

    @PostMapping("/{id}/add-to-order")
    public ResponseEntity<DisplayOrderDto> addToOrder(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dishApplicationService.addToOrder(id, user.getUsername()));
    }

    @PostMapping("/{id}/remove-from-order")
    public ResponseEntity<DisplayOrderDto> removeFromOrder(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dishApplicationService.removeFromOrder(id, user.getUsername()));
    }

}
