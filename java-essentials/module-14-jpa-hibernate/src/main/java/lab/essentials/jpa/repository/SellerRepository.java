package lab.essentials.jpa.repository;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lab.essentials.jpa.model.Seller;

/** A plain JPA repository, not a Spring Data interface. The caller owns its unit of work. */
public final class SellerRepository {
    private final EntityManager entityManager;

    public SellerRepository(EntityManager entityManager) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager");
    }

    public void insert(Seller seller) {
        entityManager.persist(seller);
    }

    public Optional<Seller> findById(long id) {
        return Optional.ofNullable(entityManager.find(Seller.class, id));
    }

    public List<Seller> findAll() {
        return entityManager.createQuery("select s from Seller s order by s.id", Seller.class).getResultList();
    }

    /** Fetches the relationships used by the example before its EntityManager is closed. */
    public Optional<Seller> findWithRelationships(long id) {
        return entityManager.createQuery("""
                select distinct s from Seller s
                join fetch s.department
                left join fetch s.profile
                left join fetch s.skills
                where s.id = :id
                """, Seller.class).setParameter("id", id).getResultList().stream().findFirst();
    }

    /** merge returns a managed copy; the detached argument itself does not become managed. */
    public Seller merge(Seller seller) {
        return entityManager.merge(seller);
    }

    public boolean deleteById(long id) {
        Optional<Seller> seller = findById(id);
        seller.ifPresent(entityManager::remove);
        return seller.isPresent();
    }
}
