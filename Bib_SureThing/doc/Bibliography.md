# Bibliography

The purpose of the bibliography is to store a set of publications related to one broad topic and associated meta-data.

The bibliography topic should be wide, as the idea is for the bibliography to contain up to hundreds of publications.

The central component of the bibliography is the publication database in BibTeX format.

Each publication needs to have a unique identifier, so it can be accurately referenced and stored in a specific folder.


## Bibliography identifier

The identifier of the bibliography is the topic, without spaces, with first letters of words capitalized.

_Example:_

For a bibliography about distributed systems, the identifier should be **DistributedSystems**. 


## Publication identifier

The identifier rule aims to be simple and mnemonic regarding author names and dates.
<!--
However, no information is are given regarding the publication contents.
-->

Each publication is identified by the last name of the first author with the two last digits of the publication year.

When there is a conflict, the identifier should be suffixed with letters: a, b, c, ...

If there are different authors with the same last name, then initials can be added to the newest entry, to distinguish between them.


_Example:_

For this publication:

Matos, D. R.; Pardal, M. L. & Correia, M.
Rectify: Black-Box Intrusion Recovery in PaaS Clouds 
18th International Middleware Conference, ACM, 2017 

The identifier is **Matos17**.

If there was another publication by the same Matos on the same year, it would be identified as **Matos17a**.

If there was a publication by another Matos, let us say A. Matos, then the identifier would be **AMatos17**.  
This publication would still be stored in the **M** folder.


## Organization

### Root folder

The root folder of the bibliography should be named "Bib_" concatenated with the identifier.

_Example:_

Bib_DistributedSystems


### Database

The publication database should be stored in the root folder of the bibliography in BibTeX format.

/DistributedSystems.bib

The identifier for each entry should be the publication identifier.


### Folders

Inside the root folder, there is one folder for each letter in the alphabet.

* /A
* /B
* ...
* /Z


For each publication, there should be a folder named with the identifier of the publication.

For our example:

* /M/Matos17


### Publication folder

The publication folder should store the publication PDF, images, etc.

The main file name should start with the publication identifier but can add more information about the conference, main topic, indication if it is a survey, name of the system, etc.
The idea is to facilitate finding the document in file searches.


_Example_:

Matos17_Middleware_Rectify.pdf

Also in the folder, place a **README.md** in Markdown format ([GitHub dialect](https://help.github.com/categories/writing-on-github/)) with review notes about the paper.
These files are recognized by Git and displayed as rich text.

MarkDown allows links to other files.

_Example:_ 

"See also: [Matos17](/M/Matos17/README.md)"

This allows custom navigation inside the notes.
<!--
It is a very simplified Wiki.
-->

			
## Recommended tools

### JabRef

The recommended tool for managing the publication database is [JabRef](https://www.jabref.org).

JabRef can be configurated to validate the publication identifiers, as stated above.

The configuration steps are:
go to 'Options', 'Preferences', 'BibTeX key generator'.
Default pattern is: \[auth\]\[shortyear\] 

JabRef can be configured to automatically locate the publication PDF, if the file name starts with the publication identifier.

The configuration steps are:
go to 'Options', 'Preferences', 'File'.
Main file directory: 'Autolink files with names starting with the BibTeX key'.


### Git

The recommended tool for version control of files and annotations is [Git](https://git-scm.com/).

The Git repository can be hosted at [GitHub](https://github.com) as private repository or in [GitLab](https://gitlab.com).

The use of hosted Git allows creating a custom wiki in a simple way, through the use of **README.md** files in each folder.
These files are written in [Markdown syntax](https://github.com/adam-p/markdown-here/wiki/Markdown-Cheatsheet) that allows formatting and adding links to other documents.

#### Alternative storage

One downside to the Git option, is that the local version repository requires significant disk space to store the complete file history.

As alternative, SVN can be used as it keeps only the latest committed version in local storage.

Another option is to use cloud file storage and synchronization tools like Dropbox, OneDrive or Google Drive.
All of them store only the latest version locally and also have options to keep file history on the cloud (albeit limited in time and/or number of versions). 

----

2018-08-04
Miguel Pardal
