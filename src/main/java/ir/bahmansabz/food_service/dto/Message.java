package ir.bahmansabz.food_service.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    private Integer message_id;
    private From from;
    private Chat chat;
    private String text;
}
