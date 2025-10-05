# 🧪 Guide d'exécution des tests

## 📋 Vue d'ensemble

Notre suite de tests comprend :
- ✅ **Tests unitaires** : NoteServiceTest (rapides, isolés)
- ✅ **Tests d'intégration** : NoteControllerIntegrationTest (complets, réalistes)

---

## 🚀 Lancer tous les tests

### Via Maven (recommandé)

```bash
cd backend-spring
mvn test
```

**Ce que Maven fait :**
1. Compile le code source
2. Compile les tests
3. Exécute tous les tests
4. Génère un rapport

---

## 🎯 Lancer des tests spécifiques

### Un seul fichier de test

```bash
# Tests unitaires uniquement
mvn test -Dtest=NoteServiceTest

# Tests d'intégration uniquement
mvn test -Dtest=NoteControllerIntegrationTest
```

### Un seul test

```bash
# Format : -Dtest=ClassName#methodName
mvn test -Dtest=NoteServiceTest#createNote_ShouldReturnNoteDto_WhenValidInput
```

---

## 📊 Interpréter les résultats

### ✅ Succès (tous les tests passent)

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.cbxgroup.notecollab.service.NoteServiceTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.523 s
[INFO] Running com.cbxgroup.notecollab.controller.NoteControllerIntegrationTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.145 s
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

**Analyse :**
- `Tests run: 14` → 14 tests exécutés
- `Failures: 0` → Aucun échec
- `Errors: 0` → Aucune erreur
- `Skipped: 0` → Aucun test ignoré
- **BUILD SUCCESS** → ✅ Tout est OK !

---

### ❌ Échec (au moins un test échoue)

```
[ERROR] Tests run: 6, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.523 s <<< FAILURE!
[ERROR] createNote_ShouldReturnNoteDto_WhenValidInput  Time elapsed: 0.123 s  <<< FAILURE!
org.opentest4j.AssertionFailedError: 
Expected :New Note
Actual   :null
```

**Analyse :**
- `Failures: 1` → 1 test a échoué
- Le test `createNote_ShouldReturnNoteDto_WhenValidInput` a échoué
- Raison : `Expected :New Note` mais `Actual :null`
- **Action :** Corriger le code et relancer les tests

---

## 🔍 Options utiles de Maven

### Mode verbose (plus de détails)

```bash
mvn test -X
```

### Ignorer les tests (pour compiler seulement)

```bash
mvn install -DskipTests
```

### Exécuter les tests en parallèle (plus rapide)

```bash
mvn test -T 4  # 4 threads
```

---

## 📈 Rapport de couverture de code (optionnel)

### Avec JaCoCo

1. Ajoutez JaCoCo dans `pom.xml` (déjà inclus si vous utilisez Spring Boot)
2. Lancez :

```bash
mvn test jacoco:report
```

3. Ouvrez le rapport : `target/site/jacoco/index.html`

**Le rapport affiche :**
- % de lignes couvertes par les tests
- % de branches couvertes
- % de méthodes testées

---

## 🐛 Debugging des tests

### Lancer un test en mode debug dans IntelliJ

1. Ouvrez le fichier de test
2. Cliquez sur la flèche verte à côté du test
3. Choisissez "Debug 'NomDuTest'"
4. Ajoutez des breakpoints où nécessaire

### Afficher les logs pendant les tests

Modifiez `src/test/resources/application-test.properties` :

```properties
logging.level.root=DEBUG
logging.level.com.cbxgroup.notecollab=DEBUG
```

---

## 🎯 Bonnes pratiques

### 1. Lancer les tests AVANT de commiter

```bash
git add .
mvn test  # ✅ Vérifier que tout passe
git commit -m "Nouvelle feature"
```

### 2. Tests automatiques dans CI/CD

Ajoutez dans votre pipeline :

```yaml
# .github/workflows/ci.yml
- name: Run tests
  run: mvn test
```

### 3. Tests avant de merger une PR

```bash
git checkout main
git pull
git checkout feature-branch
git rebase main
mvn clean test  # Vérifier que tout fonctionne
```

---

## 📊 Statistiques attendues

| Métriques | Valeur |
|-----------|--------|
| **Tests unitaires** | 6 tests |
| **Tests d'intégration** | 8 tests |
| **Total** | 14 tests |
| **Temps d'exécution unitaires** | ~0.5s |
| **Temps d'exécution intégration** | ~3s |
| **Temps total** | ~4s |

---

## 🔥 Troubleshooting

### Problème : Tests d'intégration échouent (erreur de connexion BD)

**Solution :** Vérifiez que H2 est bien configuré dans `application-test.properties`

### Problème : "No tests were found"

**Solution :** Vérifiez que :
- Les classes de test sont dans `src/test/java`
- Les classes finissent par `Test` ou commencent par `Test`
- Les méthodes sont annotées avec `@Test`

### Problème : Tests passent en local mais échouent en CI

**Causes possibles :**
- Différences de timezone
- Dépendances manquantes
- Base de données non configurée

**Solution :** Utiliser H2 en mémoire pour les tests (déjà configuré)

---

## ✅ Checklist avant de valider

- [ ] Tous les tests passent (`mvn test`)
- [ ] Aucun test ignoré sans raison
- [ ] Couverture de code > 80%
- [ ] Les tests sont rapides (< 5s au total)
- [ ] Les tests sont isolés (pas d'interdépendances)
- [ ] Les tests sont déterministes (même résultat à chaque fois)

---

## 🎉 Félicitations !

Si tous vos tests passent, votre code est de qualité et prêt à être déployé ! 🚀
