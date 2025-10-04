package com.cbxgroup.notecollab.specification;

import com.cbxgroup.notecollab.entity.Note;
import com.cbxgroup.notecollab.entity.NoteTag;
import com.cbxgroup.notecollab.entity.Tag;
import com.cbxgroup.notecollab.entity.User;
import com.cbxgroup.notecollab.entity.Visibility;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

/**
 * Spécifications JPA pour construire des requêtes dynamiques sur les notes.
 * 
 * CONCEPT DE SPECIFICATION :
 * Une Specification est une fonction qui prend :
 * - Root : L'entité racine (Note)
 * - CriteriaQuery : La requête
 * - CriteriaBuilder : Le constructeur de critères
 * 
 * Et retourne un Predicate (condition WHERE).
 * 
 * AVANTAGES :
 * - Réutilisable et composable
 * - Type-safe (erreurs à la compilation)
 * - Testable unitairement
 * - Lisible et maintenable
 * 
 * EXEMPLE D'UTILISATION :
 * Specification<Note> spec = Specification
 *     .where(hasOwner(user))
 *     .and(titleContains("Java"))
 *     .and(hasTag("Tutorial"));
 * 
 * List<Note> notes = noteRepository.findAll(spec);
 */
public class NoteSpecification {

    /**
     * Filtre par propriétaire.
     * 
     * OBLIGATOIRE : Assure qu'un utilisateur ne voit que ses propres notes.
     * 
     * SQL généré : WHERE owner_id = ?
     * 
     * @param owner L'utilisateur propriétaire
     * @return Specification
     */
    public static Specification<Note> hasOwner(User owner) {
        return (root, query, criteriaBuilder) -> {
            if (owner == null) {
                return criteriaBuilder.conjunction(); // WHERE 1=1 (toujours vrai)
            }
            return criteriaBuilder.equal(root.get("owner"), owner);
        };
    }

    /**
     * Filtre par recherche dans le titre (insensible à la casse).
     * 
     * Recherche les notes dont le titre CONTIENT la chaîne de recherche.
     * 
     * SQL généré : WHERE LOWER(title) LIKE LOWER('%query%')
     * 
     * EXEMPLE :
     * query = "java"
     * Trouve : "Introduction à Java", "JAVA Tutorial", "Learning java"
     * 
     * @param query La chaîne de recherche
     * @return Specification
     */
    public static Specification<Note> titleContains(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (query == null || query.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // Pas de filtre
            }
            
            // Convertit titre et query en minuscules pour recherche insensible à la casse
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("title")),
                "%" + query.toLowerCase() + "%"
            );
        };
    }

    /**
     * Filtre par tag (label du tag).
     * 
     * Recherche les notes qui ont un tag avec le label spécifié.
     * 
     * SQL généré :
     * WHERE EXISTS (
     *   SELECT 1 FROM note_tags nt
     *   JOIN tags t ON nt.tag_id = t.id
     *   WHERE nt.note_id = notes.id
     *   AND t.label = ?
     * )
     * 
     * RELATION MANY-TO-MANY :
     * Note → NoteTag → Tag
     * On doit faire une jointure pour accéder au label du tag.
     * 
     * @param tagLabel Le label du tag
     * @return Specification
     */
    public static Specification<Note> hasTag(String tagLabel) {
        return (root, query, criteriaBuilder) -> {
            if (tagLabel == null || tagLabel.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // Pas de filtre
            }

            // Jointure : Note → NoteTag → Tag
            // LEFT JOIN pour ne pas perdre les notes sans tags
            Join<Note, NoteTag> noteTagJoin = root.join("noteTags", JoinType.INNER);
            Join<NoteTag, Tag> tagJoin = noteTagJoin.join("tag", JoinType.INNER);

            // Condition : tag.label = tagLabel
            return criteriaBuilder.equal(tagJoin.get("label"), tagLabel);
        };
    }

    /**
     * Filtre par visibilité.
     * 
     * SQL généré : WHERE visibility = ?
     * 
     * @param visibility Le niveau de visibilité (PRIVATE, SHARED, PUBLIC)
     * @return Specification
     */
    public static Specification<Note> hasVisibility(Visibility visibility) {
        return (root, query, criteriaBuilder) -> {
            if (visibility == null) {
                return criteriaBuilder.conjunction(); // Pas de filtre
            }
            return criteriaBuilder.equal(root.get("visibility"), visibility);
        };
    }

    /**
     * Filtre par contenu (recherche dans contentMd).
     * 
     * SQL généré : WHERE LOWER(content_md) LIKE LOWER('%query%')
     * 
     * @param query La chaîne de recherche
     * @return Specification
     */
    public static Specification<Note> contentContains(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (query == null || query.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("contentMd")),
                "%" + query.toLowerCase() + "%"
            );
        };
    }

    /**
     * Recherche globale (titre OU contenu).
     * 
     * SQL généré : 
     * WHERE (LOWER(title) LIKE LOWER('%query%') 
     *     OR LOWER(content_md) LIKE LOWER('%query%'))
     * 
     * @param query La chaîne de recherche
     * @return Specification
     */
    public static Specification<Note> globalSearch(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (query == null || query.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            String searchPattern = "%" + query.toLowerCase() + "%";
            
            return criteriaBuilder.or(
                criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("title")),
                    searchPattern
                ),
                criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("contentMd")),
                    searchPattern
                )
            );
        };
    }
}
