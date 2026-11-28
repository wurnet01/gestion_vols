# Système de Gestion des Vols – Java Swing (Mini-projet n°07)

Application desktop liée au schéma Oracle `GESTIOS_VOLS_V1` (scripts dans `sql/`).
Java 17 ou plus requis.

## Mise en route
1. Exécuter `sql/01_creer_utilisateur.sql` (SYSTEM), puis `02_schema.sql` et `03_donnees_test.sql` (GESTIOS_VOLS_V1).
2. Copier `ojdbc11.jar` (ou `ojdbc8.jar`) dans `lib/`.
3. Compiler : `./build.sh` (Windows : `build.bat`)
4. Lancer : `./run.sh` (Windows : `run.bat`)

Sans Oracle : `./run-demo.sh`, ou choisir « Mode démo » dans la fenêtre d'erreur de connexion.
Paramètres de connexion : `config.properties`.

## Comptes (créés automatiquement au premier lancement)
| Rôle | Login | Mot de passe |
|---|---|---|
| Responsable des vols | admin | admin123 |
| Pilote | p001, p002, p003 | pilote123 |

Les mots de passe sont stockés hachés (PBKDF2-SHA256 salé) dans `UTILISATEUR.MOT_DE_PASSE`.

## Correspondance avec le rapport
| Besoin | Où dans l'application |
|---|---|
| BF01 S'authentifier | Fenêtre de connexion (rôles ADMIN / PILOTE) |
| BF02 Compagnies | Onglet Compagnies |
| BF03 Avions + disponibilité | Onglet Avions, bouton « Vérifier la disponibilité » |
| BF04 Pilotes + planning | Onglet Pilotes, bouton « Consulter le planning » |
| BF05–BF08 Vols, programmer, affecter | Onglet Vols : « Programmer un vol », « Affecter avion / pilote », « Annuler le vol » |
| BF09 Planning | Onglet Planning (le pilote ne voit que le sien) |

Programmer un vol suit le diagramme de séquence : saisie → affectation → vérification de
disponibilité (chevauchement horaire d'un même avion ou pilote le même jour, vols annulés ignorés)
→ confirmation, ou avertissement détaillé sans enregistrement.

Test de la logique métier : `javac -cp out -d test-out test/SmokeTest.java && java -cp out:test-out SmokeTest`


pour la compilation, Nazim execute cette commande : 
javac -encoding UTF-8 -d out src/gestionvols/*.java src/gestionvols/model/*.java src/gestionvols/dao/*.java src/gestionvols/service/*.java src/gestionvols/ui/*.java

pour executer l'application beta sans avoir besoin d'oracle execute cette commande : 
java -cp out gestionvols.Main