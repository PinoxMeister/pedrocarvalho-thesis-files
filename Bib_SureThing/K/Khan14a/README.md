# Comments on _Khan14a_: _'Who, When, and Where?' Location Proof Assertion for Mobile Devices_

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
 
**Description of collusion attacks**


## See also

_(links to other publications)_


## Comparison

_Are these important and relevant for our work?_

_How do we distinguish from them?_


## Detailed Comments

_What else is noteworthy in the publication?_

Khan et al. introduced a new method for creating a collusion resistant protocol. 
Like the systems presented before, it also focuses on witnesses, that can prove that a user was at a given place, at a given time. 
However, in this work, another entity is added to the system. This entity is the **Location Authority (LA)** that is responsible for giving LPs for a particular area. 

They also consider the hypothesis of this LA being a malicious entity. 
The main change from the previous systems is that the Prover does not broadcast a request asking for LPs. 
The Prover sends a message directly to the Location Authority
that is responsible for selecting a random witness in that site to provide an assertion for the Prover’s claim. 
This prevents provers from selecting target witnesses so that they can collude with each other.
Even if they do so, the addition of a LA between their communications will make it very hard to execute a collusion attack. 
After generating an asserted proof, the Witness sends it back to the LA so it can then forward it to the Prover. 
These communications between entities have to occur within a time threshold previously defined, to avoid replay attacks. 
If two of these entities collude, the system will be able to detect it. 
The case where the three of them collude (P, W and LA) is not considered.
