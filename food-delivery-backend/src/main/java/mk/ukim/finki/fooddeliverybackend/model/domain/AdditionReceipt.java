package mk.ukim.finki.fooddeliverybackend.model.domain;

import jakarta.persistence.*;

@Entity
public class AdditionReceipt {
    @Id
    @Column(length = 320)
    private String requestId;
    private Long dishId;
    @Lob
    private String response;

    protected AdditionReceipt() {}

    public AdditionReceipt(String requestId, Long dishId, String response) {
        this.requestId = requestId;
        this.dishId = dishId;
        this.response = response;
    }

    public Long getDishId() { return dishId; }
    public String getResponse() { return response; }
}
