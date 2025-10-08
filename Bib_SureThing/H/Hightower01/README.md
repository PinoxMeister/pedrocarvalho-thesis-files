# Comments on _Hightower01_: Location Systems for Ubiquitous Computing

Authors: _author names_

Reviewers: _JF_


## Contribution
_What are the major issues addressed in this publication?_

_What are the main contributions (as stated by the authors)?_


### Strengths
_What are the strengths of the publication?_
 
### Weaknesses
_What are the weak points in this publication?_ 

### Points of interest

System characteristics, assumptions

Examples or scenarios

Evaluation data sets

_(something else that may be useful)_
 

## See also

_(links to other publications)_


## Comparison

_Are these important and relevant for our work?_

_How do we distinguish from them?_


## Detailed Comments

_What else is noteworthy in the publication?_


Hightower et al. [8] created a list of location systems properties and we will highlight the following: techniques to obtain location; physical and symbolic location; absolute and relative location and scale.

2.1.1 Estimation Techniques

There are three different techniques for calculating the location of a user. 
The techniques are not mutually exclusive and can be used together:

- Triangulation - Use distance or angle measurements between known points;
- Proximity - Location given by being close to a given point;
- Scene Analysis - Examine the environment and be able to infer location from it.

2.1.2 Physical and Symbolic Location

Two different types of location can be provided by a location-based system:

- Physical - Provides physical positioning (e.g. latitude and longitude coordinates);
- Symbolic - Abstract and logical notions of location (e.g. in the university; on a bus).

As before, the two properties are not mutually exclusive. Physical locations can be interpreted and moved to a symbolic representation. 
The same physical location can also be interpreted as two different symbolic locations by different applications.

2.1.3 Absolute and Relative Location

A location can also be classified according to its relativeness. 
There are two ways of classifying it:
- Absolute - A common shared reference system is used to understand the location (e.g. all systems with Global Positioning System (GPS) use latitude and longitude);
- Relative - Each object or user to be located has its own reference system (e.g. Alice is near Bob; Alice is to the left of Bob).

An absolute location can be transformed into a relative one if there is a relative point that we can use to describe the location. 
The opposite is also possible since a relative location can be turned into an absolute one, but only if we know the absolute locations of the relative points that we are using to
describe the original location

2.1.4 Scale

The scale of a location-based system takes into account two measurements: the coverage area per unit of infrastructure installed and the capability of the system to handle an increasing number of objects.
The cost of installation of further infrastructure and the middleware complexity when working with high amounts of data are two of the obstacles for scaling up location-based systems.