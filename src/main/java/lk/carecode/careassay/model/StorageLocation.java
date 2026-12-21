package lk.carecode.careassay.model;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "storage_location")
public class StorageLocation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @ManyToOne
    private StorageLocation parent;
    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public StorageLocation getParent() { return parent; }
    public void setParent(StorageLocation parent) { this.parent = parent; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** Full path, for example "Cold room / Freezer 2 / Shelf B". */
    public String getPath() { return parent == null ? name : parent.getPath() + " / " + name; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof StorageLocation && id != null && id.equals(((StorageLocation) o).id)); }

    @Override
    public int hashCode() { return StorageLocation.class.hashCode(); }
}
