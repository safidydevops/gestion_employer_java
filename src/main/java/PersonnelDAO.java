import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;

public class PersonnelDAO {
    // L'EntityManagerFactory lit le fichier persistence.xml (GestionPersonnelPU)
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("GestionPersonnelPU");

    // 1. CREATE (Ajouter un employé)
    public void create(Personnel p) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(p); // Hibernate génère le INSERT INTO automatiquement
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // 2. READ ALL (Récupérer la liste complète)
    public List<Personnel> readAll() {
        EntityManager em = emf.createEntityManager();
        try {
            // Utilisation de JPQL (Java Persistence Query Language) au lieu du SQL pur
            return em.createQuery("SELECT p FROM Personnel p", Personnel.class).getResultList();
        } finally {
            em.close();
        }
    }

    // 3. UPDATE (Modifier un employé)
    public void update(Personnel p) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(p); // Synchronise l'état de l'objet avec la base de données
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // 4. DELETE (Supprimer un employé)
    public void delete(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Personnel p = em.find(Personnel.class, id);
            if (p != null) {
                em.remove(p); // Génère le DELETE
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}