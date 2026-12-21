package lk.carecode.careassay.model;

import java.io.Serializable;
import javax.persistence.*;

/** The last number used in a series. The row is locked while a number is taken. */
@Entity
@Table(name = "number_sequence")
public class NumberSequence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(length = 30)
    private String name;
    @Column(nullable = false)
    private long lastNumber;

    protected NumberSequence() { }

    public NumberSequence(String name) { this.name = name; }

    public long next() { return ++lastNumber; }
}
