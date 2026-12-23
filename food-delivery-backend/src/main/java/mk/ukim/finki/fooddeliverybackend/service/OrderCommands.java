package mk.ukim.finki.fooddeliverybackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import mk.ukim.finki.fooddeliverybackend.dto.domain.DisplayOrderDto;
import mk.ukim.finki.fooddeliverybackend.model.domain.AdditionReceipt;
import mk.ukim.finki.fooddeliverybackend.service.application.DishApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderCommands {
    private final DishApplicationService dishes;
    private final EntityManager db;
    private final ObjectMapper mapper;

    public OrderCommands(DishApplicationService dishes, EntityManager db, ObjectMapper mapper) {
        this.dishes = dishes;
        this.db = db;
        this.mapper = mapper;
    }

    // Persist the response and the reservation atomically, including across restarts.
    @Transactional
    public DisplayOrderDto add(Long dish, String username, UUID key) {
        if (key == null) return dishes.addToOrder(dish, username);
        String id = username + ":" + key;
        try {
            var receipt = db.find(AdditionReceipt.class, id);
            if (receipt != null) {
                if (!dish.equals(receipt.getDishId()))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Key already used for another dish.");
                return mapper.readValue(receipt.getResponse(), DisplayOrderDto.class);
            }
            var order = dishes.addToOrder(dish, username);
            db.persist(new AdditionReceipt(id, dish, mapper.writeValueAsString(order)));
            return order;
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not process order receipt", ex);
        }
    }
}
