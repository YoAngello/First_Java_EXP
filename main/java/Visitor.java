import lombok.Data;
import java.util.List;

@Data
public class Visitor {
    private String name;
    private String surname;
    private String Phone;
    private List<Book> favoriteBooks;
    boolean subscribed;
}

