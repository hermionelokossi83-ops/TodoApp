Projet réalisé en binôme par:
LOKOSSI Hermione et METE-DEQUENO Astride
# Todo App

Application Android de gestion de tâches (liste de choses à faire), écrite en **Kotlin** avec les **Views / layouts XML** et le **View Binding**.

Projet réalisé par **Hermione LOKOSSI** et **Astride METE-DEQUENO** (Licence 3 Réseaux et Télécommunications, HECM Calavi).
Vidéo d'explication du code : https://drive.google.com/file/d/1f6rjs8FCDToZspf0Bw5Rq79KOVosBLZm/view?usp=sharing


## Fonctionnalités

- Afficher la liste des tâches, triées par date de fin.
- Ajouter une tâche : saisir un titre puis appuyer sur **Add**, ce qui ouvre le formulaire complet.
- Cocher une tâche pour la passer en **Done** (le titre est alors barré), la décocher pour revenir à **To do**.
- Consulter le détail d'une tâche : titre, date de fin, statut, description.
- Modifier une tâche (titre, description, date de fin, statut) ou la supprimer.
- Les tâches sont conservées quand l'application est fermée.

## Les trois écrans

| Écran | Classe | Layout | Rôle |
|---|---|---|---|
| Liste | `MainActivity` | `activity_main.xml` + `item_task.xml` | Titre, saisie rapide, liste des tâches |
| Détail | `DetailActivity` | `activity_detail.xml` | Voir une tâche, changer son statut, la modifier ou la supprimer |
| Formulaire | `FormActivity` | `activity_form.xml` | Créer ou modifier : Title, Description, End Date, Status |

## Structure du projet

```
app/src/main/
  java/com/example/todoapp/
    Task.kt              modèle : data class Task et enum Status
    TaskRepository.kt    lecture / écriture des tâches (SharedPreferences, JSON)
    TaskAdapter.kt       affichage d'une ligne de la liste (RecyclerView)
    MainActivity.kt      écran liste
    DetailActivity.kt    écran détail
    FormActivity.kt      écran formulaire
  res/layout/
    activity_main.xml    écran liste
    item_task.xml        une ligne de la liste
    activity_detail.xml  écran détail
    activity_form.xml    écran formulaire
  res/values/strings.xml tous les textes affichés
```

## Pourquoi ce découpage

- **Un layout par écran** : chaque écran a son fichier XML et sa classe Kotlin, ce qui les rend indépendants et plus faciles à lire et à modifier.
- **`item_task.xml` à part** : une ligne de liste est un modèle réutilisé pour chaque tâche par le `RecyclerView`. Il ne peut pas être écrit dans `activity_main.xml`.
- **`TaskRepository` séparé des écrans** : les activités ne savent pas comment les données sont stockées. On peut changer le stockage sans toucher à l'interface.
- **Textes dans `strings.xml`** : aucun texte en dur dans les layouts.

## Flux de mise à jour du statut d'une tâche

Il existe trois façons de changer le statut. Elles passent toutes par `TaskRepository`.

**1. Case à cocher dans la liste**
1. `TaskAdapter.onBindViewHolder` branche un écouteur `setOnCheckedChangeListener` sur la case.
2. Au clic, l'écouteur appelle `onToggle(task, isChecked)`.
3. `MainActivity.onStatusToggled` choisit `Status.DONE` si cochée, `Status.TODO` sinon.
4. Elle appelle `TaskRepository.updateStatus(id, newStatus)`, qui lit la tâche (`getById`), change son statut puis appelle `update`, qui réécrit la liste avec `saveAll`.
5. `MainActivity.refresh` recharge la liste et `TaskAdapter.submit` redessine les lignes. Une tâche `DONE` a son titre barré.

**2. Bouton « Change status » dans le détail**
`DetailActivity.onNextStatus` calcule le statut suivant (To do, In progress, Done, puis To do), appelle `TaskRepository.updateStatus`, puis `show()` pour réafficher.

**3. Liste déroulante du formulaire**
`FormActivity.onSaveClick` lit le statut choisi dans le `Spinner`, met à jour la tâche et appelle `TaskRepository.update`, puis `finish()`. L'écran précédent se rafraîchit dans `onResume`.

## Lancer le projet

1. Ouvrir le dossier du projet dans **Android Studio**.
2. Attendre la fin du Sync Gradle.
3. Choisir un émulateur ou un téléphone, puis cliquer sur ▷.

Prérequis : minSdk 24, Android Studio récent.

## Choix techniques

- **View Binding** (`viewBinding = true`) pour accéder aux vues sans `findViewById`.
- **SharedPreferences + JSON** (`org.json`) pour le stockage, afin de ne pas ajouter de dépendance.
- **RecyclerView** pour la liste (inclus dans la bibliothèque Material).
- Écouteurs écrits en **références de méthode** (`this::onAddClick`).

## Auteur

Hermione LOKOSSI
