Eclipse Setup

Voici une liste d'étapes à suivre pour mettre en place le projet sur eclipse

Prérequis : JAVA 15 ou plus

1) Ouvrir ce dossier avec eclipse et l'importer en tant que projet java (File->Open Project From Filesystem)
2) Ouvrir les propriétés du projet sur Project>Properties
3) Aller sur JAVA COMPILER et vérifier que le JDK COMPILANCE est au niveau 15 ou plus 
4) Aller sur JAVA BUILD PATH et rajouter toutes les librairies contenues dans le dossier "libs" fournies avec le projet (si eclipse ne l'a pas détecté automatiquement) dans le CLASSPATH de l'onglet "Libraries" 
5) Toujours sur JAVA BUILD PATH, aller sur l'onglet "Source" et rajouter le dossier "Resources" fourni avec le projet 
6) Appliquer les changements et tout est prêt !

La fonction MAIN se trouve dans /src/Core/RPGCore.java


Problèmes éventuels

ClassDefNotFoundError ou ClassNotFoundError -> pour régler ce problème vérifiez que, dans "run configuration" (Run>Run Configuration) sur l'onglet "Dependencies",
                                               Les entrés sont les mêmes indiqué à l'etape 4). SI ce n'est pas le cas il suffit d’appuyer sur le bouton "Restore Default Entries".

RuntimeException                            -> "The game launch was unsuccessful due lack of permissions to write on the game directory".
		    				Si vous jugez que la JVM a effectivement les droits d'écrire sur le dossier courant mais que le programme le dit autrement vous 
						pouvez toujours mettre en commentaire les deux premières lignes dans le MAIN.