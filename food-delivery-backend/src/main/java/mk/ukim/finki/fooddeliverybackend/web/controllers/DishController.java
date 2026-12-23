package mk.ukim.finki.fooddeliverybackend.web.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import mk.ukim.finki.fooddeliverybackend.service.OrderCommands;
import java.util.UUID;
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

    private final OrderCommands commands;
    @Value("${fd.require-version:false}")
    private boolean requireVersion;

    public DishController(OrderCommands commands,
            DishApplicationService dishApplicationService
    ) {
        this.commands = commands;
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
    public ResponseEntity<DisplayDishDto> update(@PathVariable Long id,
            @RequestHeader(value = "If-Match", required = false) String expected,
            @Valid @RequestBody CreateDishDto createMenuItemDto) {
        var current = dishApplicationService.findById(id).orElseThrow(() -> new DishNotFoundException(id));
        if ((requireVersion || expected != null) && !("\"" + current.version() + "\"").equals(expected))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dish changed. Reload before editing.");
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
    public ResponseEntity<DisplayOrderDto> addToOrder(@PathVariable Long id, @AuthenticationPrincipal User user,
            @RequestHeader(value = "Idempotency-Key", required = false) UUID key) {
        return ResponseEntity.ok(commands.add(id, user.getUsername(), key));
    }

    @PostMapping("/{id}/remove-from-order")
    public ResponseEntity<DisplayOrderDto> removeFromOrder(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dishApplicationService.removeFromOrder(id, user.getUsername()));
    }

}
