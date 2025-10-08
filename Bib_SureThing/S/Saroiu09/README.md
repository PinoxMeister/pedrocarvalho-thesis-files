# Comments on _Saroiu09_: _Enabling New Mobile Applications with Location Proofs_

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

The definition for Location Proof (LP) in ubiquitous systems was first given by Saroiu et al.. 

The main idea behind location proofs is that they should be a piece of information that ensures that a user was at a given place, at a given time. 
If the user presents that LP to an external service, the latter can have more assurance about the verity of the user’s claim. 
According to this paper, a location proof should have
five main fields:

- Issuer - Entity who certifies the user’s presence in a given place. Identified by the entity’s public
key;
- Recipient - User’s device. Identified by its own public key;
- Timestamp - When the LP was generated. With this field it is possible to know not only if a user was in a given place, but also when he was. If this field did not exist, a user that entered one time in a certain place would forever have a LP for that specific location;
- Location - Identify the user’s location, for example with latitude and longitude coordinates;
- Signature - Signature of the LP done by the issuer, to guarantee that it is not possible to change the content of the LP.

We can then define a LP as the following tuple: [I, R, T, L, S ] where each letter represents one of the fields above