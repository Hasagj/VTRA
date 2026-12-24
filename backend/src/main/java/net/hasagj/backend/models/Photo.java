package net.hasagj.backend.models;

import jakarta.persistence.*;
import java.util.Objects;
import org.hibernate.proxy.HibernateProxy;

@Entity
@Table(name = "photo", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "path"}))
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String path;

    @ManyToOne
    @JoinColumn(nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Card card;

    private Integer orderInCard;

    @OneToOne(fetch = FetchType.LAZY)
    private Group group;

    protected Photo() {}

    public Photo(String path, User user) {
        this.path = path;
        this.user = user;
    }

    public Long getId() {
        return this.id;
    }

    public String getPath() {
        return this.path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Card getCard() {
        return this.card;
    }

    protected void setCard(Card card) {
        this.card = card;
    }

    public Integer getOrderInCard() {
        return this.orderInCard;
    }

    protected void setOrderInCard(Integer orderInCard) {
        this.orderInCard = orderInCard;
    }

    public Group getGroup() {
        return this.group;
    }

    protected void setGroup(Group group) {
        this.group = group;
    }

    public User getUser() {
        return this.user;
    }

    protected void setUser(User user) {
        this.user = user;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;

        Class<?> oEffectiveClass = o instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();

        Class<?> thisEffectiveClass = this instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();

        if (thisEffectiveClass != oEffectiveClass) return false;

        Photo that = (Photo) o;
        return this.getId() != null && Objects.equals(this.getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : this.getClass().hashCode();
    }
}
