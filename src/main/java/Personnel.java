import jakarta.persistence.*;

@Entity
@Table(name = "personnel") // Fait le lien avec la table SQL Developer
public class Personnel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Laisse Oracle gérer l'ID auto-incrémenté
    private Long id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 100)
    private String prenom;

    @Column(name = "poste", length = 100)
    private String poste;

    @Column(name = "salaire")
    private Double salaire;

    // Constructeur vide obligatoire pour JPA/Hibernate
    public Personnel() {}

    // Constructeur pratique pour notre application
    public Personnel(String nom, String prenom, String poste, Double salaire) {
        this.nom = nom;
        this.prenom = prenom;
        this.poste = poste;
        this.salaire = salaire;
    }

    // Getters et Setters (Indispensables pour que JPA puisse lire/écrire dans l'objet)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }

    public Double getSalaire() { return salaire; }
    public void setSalaire(Double salaire) { this.salaire = salaire; }
}