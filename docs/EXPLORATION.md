# Questions d'exploration

Ces questions se répondent **en lisant le code et en le faisant tourner**, sans rien modifier.
Elles comptent pour 20 % (voir le [barème](BAREME.md)). Répondez en équipe, avec vos mots, en citant
les classes et les méthodes (ex. `Bus.tryBoard()`). Quand une question demande une expérience, notez
ce que vous avez fait et ce que vous avez observé.

Outils utiles dans IntelliJ : *Ctrl+B* (aller à la déclaration), *Alt+F7* (trouver les utilisations),
*Ctrl+F12* (structure du fichier), le débogueur et ses points d'arrêt.

---

## 1. `model` — les données de la ville
1. Comment trouve-t-on les voisins d'un nœud ? Décrivez la structure de `CityMap.neighbors` et
   expliquez les deux passes de `buildAdjacency`. Pourquoi ne pas utiliser une `List<List<Integer>>` ?

   > **Réponse :** On passe par `CityMap.neighbors(id)` qui renvoie directement la ligne `neighbors[id]` dans le tableau 2D `int[][]`. Dans `buildAdjacency`, la premiere passe compte le degre de chaque noeud dans `degree[]` pour allouer un `int[]` de la bonne taille exacte, pis la deuxieme passe remplit les voisins avec `fill[]`. On prend pas `List<List<Integer>>` parce que sa ferait plein d'objets `ArrayList` pis de boxing en `Integer`, alors que `int[][]` prend moins de memoire et est plus rapide a lire.

2. `CityMap` n'a aucun *setter* et ses listes sont copiées avec `List.copyOf`. Qu'est-ce que ça
   garantit ? Quel autre paquetage en profite, et sur quel thread ?

   > **Réponse :** Sa garantie que `CityMap` est immuable apres sa creation, personne peut changer les noeuds, les aretes ou les lignes en cours de route. Les paquetages `engine`, `trip`, `agent` et `ui` en profitent en meme temps (le thread `simulation-engine` et le thread EDT de Swing) sans avoir besoin de `synchronized`.

3. Quelle est la différence entre un **arrêt**, un **arrêt de correspondance** et un **terminus** ?
   Pour chacun, quelle méthode de `CityMap` le reconnaît ?

   > **Réponse :** Un arret c'est une intersection ou au moins une ligne passe (`isStop`). Une correspondance c'est un arret qui a deux lignes ou plus (`isTransferStop`, `linesAt(nodeId).size() >= 2`). Un terminus c'est juste le premier ou le dernier arret de chaque `BusLine`, on les retrouve avec `terminals()`.

4. *Expérience* : avec le débogueur, arrêtez-vous à la fin du constructeur de `CityMap` dans le
   scénario par défaut. Combien de nœuds ? Quel est le degré du nœud 0 ?

   > **Réponse :** En executant `CityMap` sur `TestMaps.defaultCity()` (meme ville que le scenario par defaut avec `seed = 42`), j'ai observe `nodeCount() == 811` noeuds (pour 917 aretes) et `neighbors(0).length == 5` pour le noeud 0.

## 2. `settings` — les réglages
1. Où sont les valeurs par défaut ? Que se passe-t-il, pas à pas, quand on choisit `gros-bus` dans la
   fenêtre de lancement (de `ScenarioChooser` jusqu'à `Settings.from`) ?

   > **Réponse :** Les valeurs par défaut sont dans `src/main/resources/simulation.properties` (`Settings.DEFAULTS = "/simulation.properties"`). Quand on choisit `gros-bus` dans `ScenarioChooser.choose()`, `Scenarios.load("gros-bus")` ouvre `/scenarios/gros-bus.properties` avec `Resources.open(...)` puis appelle `Settings.withOverrides(reader)`. Cette méthode charge `readDefaults()`, met `fleet.busCapacity=40` par-dessus, puis `Settings.from()` vérifie les limites avec `Keys`.

2. Pourquoi les scénarios sont-ils lus comme des **ressources** (`getResourceAsStream`) plutôt que
   comme des fichiers ? Qu'est-ce que ça change quand on lance avec le bouton Play ?

   > **Réponse :** Avec `getResourceAsStream` dans `Resources.open()`, les fichiers `.properties` passent dans le classpath (`target/classes`) et suivent le code même dans un `.jar`. Avec le bouton Play, le jeu trouve `simulation.properties` et les scénarios sans dépendre du dossier de lancement sur le disque.
3. *Expérience* : créez un scénario avec `fleet.busCapacity = 0`. Que se passe-t-il ? Quelle classe
   l'a refusé, et pourquoi est-ce mieux qu'un plantage plus tard dans la simulation ?

   > **Réponse :** J'ai charge un fichier `.properties` avec `fleet.busCapacity = 0` via `Settings.load(...)` : le chargement a tout de suite lance une `IllegalArgumentException: fleet.busCapacity = 0 : hors plage [1 .. 100]`. C'est `Keys.integer("fleet.busCapacity", 1, 100)` appelee depuis `Settings.from()` qui l'a refusee des le demarrage. C'est beaucoup mieux que d'attendre plus tard parce que sinon un `Bus` aurait `capacity == 0` et `Bus.isFull()` serait toujours vrai (aucun client pourrait monter sans erreur claire).

## 3. `graph` — Dijkstra générique
1. Expliquez le rôle de la `PriorityQueue` dans `ShortestPath.find`. Que contient chaque entrée ?

   > **Réponse :** La `PriorityQueue<Entry<N>>` sort toujours le noeud avec le plus petit cout cumule en premier (`Double.compare(a.cost(), b.cost())`). Chaque `Entry` garde juste le noeud `node` pi le cout `cost` pour s'y rendre.

2. Que sont les entrées « périmées » (*stale*) ? Pourquoi les ignorer plutôt que de les retirer de la file ?

   > **Réponse :** Une entree perimee c'est quand on avait deja mis un chemin vers ce noeud dans la file, mais qu'entre temps on a trouver un chemin moins cher. Au lieu de faire `queue.remove(...)` qui coute O(n) sur une `PriorityQueue`, `if (head.cost() > cost.get(head.node())) continue;` l'ignore direct en O(1) quand elle sort.

3. `ShortestPath` ne parle jamais de bus ni d'Uber. Trouvez ses **trois** utilisations dans le projet
   et, pour chacune, dites ce qu'est un nœud et ce que coûte un pas.

   > **Réponse :** 1) `BusLinePlanner.drawCandidate()` et `BusLinePlanner.steps()` (dans `map`) : un noeud est un `Integer` d'intersection et un pas coute `length * (1 + REUSE_PENALTY * usage)` selon le nombre de lignes deja sur la route. 2) `TripPlanner.planByBus()` (dans `trip`) : un noeud est un `Boarding(stop, line)` et un pas de `BusNetwork` coute soit les minutes de trajet + `DWELL_MINUTES`, soit `transferMinutes`. 3) `Roads.fastestRoute()` (dans `trip` dans le code de base avant notre BFS) : un noeud est un `Integer` de la carte et chaque troncon coute `1`.

4. Quelle est la complexité de `find` en fonction du nombre de nœuds et de pas ?

   > **Réponse :** C'est du O((V + E) log V) avec V le nombre de noeuds et E le nombre de pas/aretes possibles, a cause des `add` et `poll` dans la `PriorityQueue`.

## 4. `trip` — les trajets
1. Qu'est-ce qu'un `Boarding` ? Pourquoi le nœud du graphe de recherche est-il une paire
   (arrêt, ligne) et pas simplement un arrêt ? Donnez un exemple où ça change le résultat.

   > **Réponse :** `Boarding(stop, line)` veut dire qu'on est a l'arret `stop` sur la ligne `line`. On garde la ligne dans le noeud parce que changer de ligne au meme arret coute `transferMinutes` (5 min par defaut), alors que rester sur la meme ligne coute pas cette attente la. Mettons entre deux arrets voisins sur la ligne 5, si on comptait pas le cout de correspondance, Dijkstra pourrait sauter sur une autre ligne au milieu pour sauver juste un troncon alors qu'en vrai sa rajoute 5 min d'attente.

2. Comment `TripPlanner.toRides` transforme-t-il une suite de `Boarding` en une liste de `BusRide` ?

   > **Réponse :** Il parcourt la liste des `Boarding` en gardant le debut `rideStart`, pis des que `current.line() != previous.line()`, il cree un `BusRide` sur l'ancienne ligne jusqu'a `previous.stop()` et repart une nouvelle course a `current`, puis ajoute la derniere course a la fin.

3. Pourquoi `Ride` est-elle une interface `sealed` ? Où le projet profite-t-il du `switch` sur ses
   deux implémentations ?

   > **Réponse :** Comme `Ride` est `sealed permits BusRide, UberRide`, le compilateur sait qu'il existe juste ces deux types la et il oblige pas de branche `default` dans les `switch`. On en profite par exemple dans `Snapshot.view(Customer)` (et dans `Customer`) avec `switch (c.currentRide()) { case BusRide ride -> ... case UberRide ride -> ... }`.

4. Pourquoi les tarifs (`Fares`) sont-ils en **cents** dans un `long` ? Donnez un exemple d'erreur
   que causerait un `double`.

   > **Réponse :** En `double`, les nombres binaires representent pas bien les decimales comme `0.10` ou `0.60`, faque `0.1 + 0.2` donne `0.30000000000000004` et a force d'additionner des milliers de courses sa accumule des erreurs d'arrondi. En gardant des cents en `long` dans `Fares` (`Fares.of()`, `Fares.cents()` et `Fares.uberRideCents()`), toutes les additions restent exactes.

## 5. `agent` — les acteurs
1. Que fait un `Bus` quand il arrive à un terminus ? Suivez `update` et `departToNextNode`.

   > **Réponse :** Dans `Bus.update`, quand le bus est arrete (`movement.isIdle()`) et que `dwellTicksLeft` tombe a 0, il appelle `departToNextNode()`. Cette methode verifie si `index + direction < 0 || index + direction >= nodes.size()` : au terminus, elle inverse `direction = -direction` pour faire demi-tour puis lance `movement.headTo(...)` vers le noeud precedent/suivant.

2. Dessinez la machine à états d'un `Customer` (`WAITING`, `ASSIGNED`, `IN_TRANSIT`, `ARRIVED`) :
   quelles méthodes font passer d'un état à l'autre, et qui les appelle (le client ou l'Uber) ?

   > **Réponse :**
   > ```text
   > [WAITING] --(client: tryToBoard via Bus.tryBoard)--> [IN_TRANSIT] --(client: getOffAtLastStop -> finishRide)--> [ARRIVED] (ou [WAITING] si transfert)
   > [WAITING] --(Uber: tryClaim)--> [ASSIGNED] --(Uber: pickedUp)--> [IN_TRANSIT] --(Uber: droppedOff -> finishRide)--> [ARRIVED] (ou [WAITING])
   > [WAITING] --(moteur: giveUp)--> [GAVE_UP]
   > ```
   > Côté bus, c'est le client (`Customer`) qui change son état dans `tryToBoard()` et `getOffAtLastStop()`. Côté Uber, c'est `Uber` qui appelle `tryClaim()`, `pickedUp()` et `droppedOff()`. En correspondance, `finishRide()` remet l'état à `WAITING` pour la suite du trajet.
3. `Bus` et `Uber` possèdent un `Movement` au lieu d'hériter d'une classe `Vehicle`. Qu'est-ce que la
   composition apporte ici ? Qu'est-ce qu'on perdrait avec l'héritage ?

   > **Réponse :** Avec la composition, `Bus` et `Uber` utilisent `Movement` juste pour se deplacer d'un noeud a l'autre sans partager une classe parente `Vehicle`. Si on avait mis de l'heritage, on aurait force deux agents completement differents (trajet fixe aller-retour vs errance et course client) dans une meme hierarchie rigide, alors qu'ils ont juste besoin du deplacement en commun.

4. Expliquez la boucle de `Bus.tryBoard()`. Que se passerait-il avec `if (passengers < capacity) passengers++;`
   si deux clients montent en même temps ? Faites le scénario pas à pas.

   > **Réponse :** `tryBoard()` fait une boucle `while (true)` avec `passengers.get()` puis `passengers.compareAndSet(seated, seated + 1)` pour verifier et monter en une seule operation atomique. Avec `if (passengers < capacity) passengers++;`, deux clients sur deux threads peuvent lire `passengers == 4` (capacite 5) en meme temps, entrer tous les deux dans le `if`, et faire `passengers++` deux fois, donc le bus monte a 6/5.

5. Même question pour `Customer.tryClaim()` et deux Uber.

   > **Réponse :** C'est pareil dans `Customer.tryClaim()` avec `state.compareAndSet(State.WAITING, State.ASSIGNED)`. Sans le CAS atomique, deux Uber libres qui verifient `state == WAITING` en meme temps pourraient tous les deux reserver le meme client et rouler vers lui en double.

6. À quoi servent `VehicleView` et `CustomerView` ? Pourquoi l'interface ne lit-elle pas directement les `Bus` ?

   > **Réponse :** Ce sont des `record` immuables crees par `Bus.view()` et `Snapshot.view()`, puis copies dans le `Snapshot` pendant `Snapshot.capture()`. L'interface (EDT de Swing) lit jamais `Bus` ou `Customer` directement parce que ces objets changent sur le thread du moteur, donc l'interface pourrait voir des donnees a moitie modifiees.

## 6. `metrics` — les compteurs
1. Pourquoi `compteur++` sur un `long` perd-il des mises à jour quand plusieurs threads l'exécutent ?
   Décomposez l'instruction en étapes.

   > **Réponse :** `compteur++` fait trois etapes separees : lire la valeur en memoire, calculer `+ 1`, puis ecrire la nouvelle valeur. Dans `Metrics` (ex. `recordDelivery()` ou `recordBoarding()`), si deux threads clients lisent mettons `10` en meme temps, les deux calculent `11` et ecrivent `11`, faque une incrementation est perdue.

2. Pourquoi `LongAdder` plutôt que `AtomicLong` ici ? Dans quel cas `AtomicLong` serait-il meilleur ?

   > **Réponse :** `LongAdder` divise la contention sur plusieurs cellules internes quand beaucoup de threads ecrivent en parallele (pendant la phase des clients), alors qu'un `AtomicLong` force tous les threads a reboucler sur la meme variable. Par contre `AtomicLong` est meilleur pour garder un maximum avec `accumulateAndGet(x, Math::max)` comme `longestWaitTicks` (Q1).

3. *Expérience* : lancez `MetricsRaceTest` et `BoardingRaceTest`. Remplacez temporairement le
   `LongAdder` de `delivered` par un `long` et relancez : que voyez-vous ? (Remettez le code ensuite.)

   > **Réponse :** `BoardingRaceTest` passe toujours (1/1), mais `MetricsRaceTest.noLostUpdates` plante à la ligne 44 (`expected: <800000> but was: <445385>`). Les 8 threads perdent environ 354 615 incrémentations à cause de `delivered++`. En remettant `LongAdder`, les 3 tests repassent (`Tests run: 3, Failures: 0`).

## 7. `engine` — le moteur
1. Décrivez les 4 phases d'un tick dans `Simulation.tick()`. Lesquelles sont parallèles ? Pourquoi
   seulement celles-là ?

   > **Réponse :** 1) Les bus avancent un par un sur le thread du moteur (`bus.update(tick)`), puis `busStops.refresh(buses)`. 2) Les Uber agissent en parallele avec `ubers.parallelStream()`. 3) Les clients agissent en parallele en deux temps (`getOffIfArrived`, ensuite `boardIfPossible`). 4) Retour sur le thread du moteur pour le bilan : `eventLog.drain()`, retrait des clients `ARRIVED`, ajout des nouveaux clients et `publishSnapshot()`. Juste les phases 2 et 3 sont en parallele parce qu'il peut y avoir beaucoup d'agents et qu'ils ont deja des mecanismes atomiques (`tryClaim`, `tryBoard`), alors que modifier les listes principales ou construire le snapshot doit se faire sur un seul thread.

2. Comment la boucle de `Simulation.run()` garde-t-elle un rythme fixe ? Que fait-elle quand elle
   prend du retard (`MAX_LAG_NANOS`) ?

   > **Réponse :** Elle calcule l'heure cible du prochain tick avec `nextTick += tickPeriodNanos()` et dort le temps qui reste avec `LockSupport.parkNanos(wait)`. Si le retard depasse `MAX_LAG_NANOS` (0,25 s), elle remet `nextTick = System.nanoTime()` pour arreter d'essayer de rattraper tous les ticks manques d'un coup.

3. Comment le « rythme du moteur » du tableau de bord est-il mesuré ? Que signifie un rythme sous la cible ?

   > **Réponse :** Dans `DashboardPanel.refresh()`, le panneau met a jour le label `engineRate` en comparant les ticks ecoules depuis la derniere seconde reelle (`lastTick`, `lastMeasureNanos`) contre le rythme vise (`simulation.ticksPerSecond() * simulation.speed()`). S'il reste sous la cible, le thread du moteur a trop de travail par tick et arrive plus a suivre la vitesse demandee.

4. *Expérience* : posez un point d'arrêt dans `Customer.update` et lancez en mode Debug. Dans le
   panneau *Threads*, quels threads voyez-vous ? Lequel exécute ce code ?

   > **Réponse :** Dans le panneau Threads on voit le thread de l'interface Swing (`AWT-EventQueue-0`), le thread moteur `simulation-engine` créé par `Simulation.start()`, les workers `ForkJoinPool.commonPool-worker-*` du `parallelStream()` et les threads de la JVM (`Reference Handler`, `Finalizer`, `Signal Dispatcher`). Comme `Simulation.tick()` appelle directement `getOffIfArrived()` et `boardIfPossible()` via `customers.parallelStream()`, le code s'exécute sur `simulation-engine` et les workers `ForkJoinPool.commonPool-worker-*`.
5. Faites un tableau des structures partagées (`Bus.passengers`, `Customer.state`, les compteurs de
   `Metrics`, `Simulation.snapshot`, la vitesse et la pause) : pour chacune, quels threads **écrivent**,
   quels threads **lisent**, et quel mécanisme rend l'accès sûr (`AtomicInteger`, `AtomicReference`,
   `LongAdder`, `volatile`, immuabilité) ?

   > **Réponse :**
   > | Structure | Qui écrit | Qui lit | Mécanisme |
   > |---|---|---|---|
   > | `Bus.passengers` | Threads clients (`parallelStream`) | Moteur / `Snapshot.capture` | `AtomicInteger` (`compareAndSet`) |
   > | `Customer.state` | Threads Uber et clients | Moteur / `Snapshot.capture` | `AtomicReference<State>` |
   > | Compteurs de `Metrics` | Threads clients et moteur | Moteur (`Snapshot.capture`) | `LongAdder` et `AtomicLong` |
   > | `Simulation.snapshot` | Thread `simulation-engine` | Thread Swing (EDT) | `volatile` + `Snapshot` immuable |
   > | `speed` et `paused` | Thread Swing (EDT) | Thread `simulation-engine` | `volatile` |
6. Le champ `snapshot` de `Simulation` est `volatile`, mais les objets `Snapshot` ne sont jamais
   verrouillés. Pourquoi est-ce suffisant ? Que pourrait voir l'interface si le champ n'était pas
   `volatile`, ou si `Snapshot` était modifiable ?

   > **Réponse :** Comme `Snapshot` est un `record` immuable (ses listes sont copiees avec `List.copyOf`), personne le modifie apres sa creation, donc aucun verrou est necessaire pour le lire. Le `volatile` sur `snapshot` garantit juste que le thread de Swing voit tout de suite la nouvelle reference publiee par le moteur. Sans `volatile`, l'interface pourrait garder une vieille copie en cache et pas avancer, et si `Snapshot` etait modifiable l'interface pourrait lire un etat a moitie rempli.

## 8. `ui` — l'interface
1. Pourquoi la ville est-elle dessinée **une seule fois** dans une image (`MapRenderer`) ? Que se
   passerait-il si on redessinait les 1 000 tronçons 60 fois par seconde ?

   > **Réponse :** Parce que le décor de la ville (routes, lignes, arrêts) ne change jamais pendant la simulation : `MapRenderer.render()` le dessine une seule fois dans une `BufferedImage` mise en cache dans `SimulationPanel` (redessinée seulement si la fenêtre change de taille). Si on redessinait les ~1 000 tronçons avec l'anticrénelage 60 fois par seconde sur le thread Swing, on gaspillerait du temps CPU inutilement et l'animation deviendrait saccadée.

2. Comment `SimulationPanel` rend-il le mouvement fluide alors que le moteur ne tourne qu'à 20 ticks
   par seconde ? Trouvez le calcul d'`alpha`.

   > **Réponse :** Dans `SimulationPanel.drawVehicles()`, on calcule la fraction de temps écoulée depuis la publication du dernier snapshot par rapport à la durée d'un tick : `double alpha = Math.clamp((double) (System.nanoTime() - snapshot.publishedAtNanos()) / snapshot.tickPeriodNanos(), 0.0, 1.0);`. Ensuite, on interpole la position affichée entre l'ancienne et la nouvelle position avec `previousX + (x - previousX) * alpha` (idem pour `y`), ce qui donne un déplacement fluide à 60 images/seconde.

3. Qui appelle `DashboardPanel.refresh()`, sur quel thread, et à quelle fréquence ?

   > **Réponse :** C'est le `javax.swing.Timer` créé dans le constructeur de `MainWindow` qui appelle `dashboard.refresh()`. Il tourne sur le thread de l'interface graphique Swing (*Event Dispatch Thread* / `AWT-EventQueue-0`) toutes les `16 ms` (`FRAME_MILLIS = 16`), soit environ 60 fois par seconde.

4. Où afficheriez-vous une nouvelle statistique ? Suivez le chemin complet : `Metrics` →
   `Snapshot.capture` → `Snapshot.Stats` → `StudentPanel`.

   > **Réponse :** On ajoute le compteur dans `Metrics`, on l'inclut dans `Snapshot.Stats` lors de `Snapshot.capture(...)` (sur le thread du moteur), puis on le lit et on l'ajoute a la liste `lines` dans `StudentPanel.refresh(Snapshot)` (sur le thread Swing).


## 9. `map` — la génération et SQLite
1. Expliquez l'échantillonnage de Poisson de `RoadLayout.sampleIntersections`. Pourquoi les
   intersections ne forment-elles pas d'amas ?

   > **Réponse :** `RoadLayout.sampleIntersections()` tire jusqu'à `30 000` points au hasard dans la carte et ne garde un candidat que si sa distance avec tous les points déjà placés est d'au moins `city.intersectionSpacing()`. Comme cette distance minimale est imposée partout, deux intersections ne peuvent jamais se coller, ce qui empêche la formation d'amas.

2. En une phrase, quelle règle décide si deux intersections sont reliées par une route
   (`RoadLayout.gabrielGraph`) ? Lisez ensuite les tests `graphIsConnected` et
   `roadsNeverCrossOutsideIntersections` de `MapGeneratorTest` : que vérifient-ils, et comment ?

   > **Réponse :** Deux intersections sont reliées par une route dans `gabrielGraph` si et seulement si le cercle ayant leur segment comme diamètre ne contient aucune autre intersection (`circleIsEmpty`). Dans `MapGeneratorTest`, `graphIsConnected` lance un parcours en largeur (`reachableFrom`) depuis le nœud `0` et vérifie qu'il visite tous les `map.nodeCount()` nœuds, tandis que `roadsNeverCrossOutsideIntersections` teste toutes les paires d'arêtes non adjacentes avec le produit vectoriel (`properlyIntersect`) pour vérifier qu'aucune route ne se croise en dehors d'une intersection.

3. Quand `transit.db` est-il régénéré ? Qu'est-ce que l'« empreinte » stockée dans la table `meta` ?

   > **Réponse :** `transit.db` est régénéré dans `MapStore.loadOrGenerate()` quand le fichier n'existe pas encore, quand la table `meta` est absente, ou quand l'empreinte stockée ne correspond pas à celle demandée. L'empreinte (`fingerprint`) est une chaîne de texte de la forme `"v" + SCHEMA_VERSION + " seed=" + seed + " " + city` qui résume la version du générateur, la graine et les réglages de la ville.

4. Pourquoi la simulation ne fait-elle **aucun** accès à SQLite pendant qu'elle tourne ?

   > **Réponse :** Parce que les accès disque et les requêtes SQL sont beaucoup trop lents et imprévisibles par rapport à la mémoire vive (RAM) : faire des requêtes SQL à chaque tick ralentirait la boucle de `Simulation` et ferait chuter le rythme du moteur sous la cible.

## 10. Questions transversales
1. Dessinez le graphe des dépendances entre les 9 paquetages. Pourquoi aucune flèche ne remonte-t-elle
   vers `ui` ?

   > **Réponse :**
   > ```text
   > model <--- metrics
   > model, graph, settings <--- map
   > model, graph, settings <--- trip
   > model, trip, metrics, engine (EventLog) <--- agent
   > model, settings, trip, metrics, agent <--- engine
   > model, settings, trip, agent, engine <--- ui
   > ```
   > Aucune flèche ne remonte vers `ui` pour séparer la logique métier/simulation de l'affichage : le moteur et les agents peuvent tourner tout seuls (par exemple dans les tests JUnit) sans dépendre de Swing, tandis que l'interface se contente d'observer les `Snapshot` publiés.

2. Choisissez une classe que vous trouvez bien écrite et une que vous trouvez difficile à lire.
   Justifiez avec les règles de clean code de [`ETUDIANTS.md`](ETUDIANTS.md).

   > **Réponse :**
   > * **Classe bien écrite : `Fares`** — Elle est courte, immuable (`record`), ne fait qu'une seule responsabilité claire, utilise des constantes explicites (`CENTS_PER_DOLLAR`) sans nombres magiques, a des méthodes bien nommées (`uberRideCents`) avec Javadoc en français et évite les bugs d'arrondi en travaillant en `long`.
   > * **Classe plus difficile à lire : `DashboardPanel`** — Elle mélange beaucoup de responsabilités dans la même classe : construction de toute la mise en page Swing, écouteurs de boutons, mesure du rythme réel du moteur (`measuredTicksPerSecond`), et formatage de plusieurs blocs de statistiques.

3. Si vous deviez ajouter un troisième mode de transport (vélo en libre-service), quelles classes
   faudrait-il créer ou modifier ?

   > **Réponse :** Il faudrait ajouter la configuration de la flotte et des tarifs de vélos dans `Settings` et `simulation.properties`, créer un `BikeRide` qui implémente `Ride` (et l'ajouter à `permits`), adapter `TripPlanner` et `CustomerSpawner` pour proposer ce mode, créer l'agent/les stations dans `agent` (avec gestion atomique des vélos disponibles) et mettre à jour `Customer`, ajouter les compteurs dans `Metrics` et `Snapshot`, et enfin ajouter le rendu des vélos et de la file dans `SimulationPanel` et `VehicleRenderer`.

