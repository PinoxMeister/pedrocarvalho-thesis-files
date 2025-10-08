# Comments on _Zhu11_: _APPLAUS: A Privacy-Preserving Location Proof Updating System for Location-based Services_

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


Zhu et al. created one location proofing system known as APPLAUS. 
Its design and communication protocol has many similarities with the design presented in Figure 3.3. 
The Prover starts the protocol by requesting location proofs to nearby Witnesses via Bluetooth. 
This technology was adopted to support the communication between users due to its short communication range. 
Each witness has a certain probability of accepting a request and answer it. 
If it decides to respond, as Witness 1 and 3 in Figure 3.3, the Witness will send a LP to P. 

The proof will be forwarded by P to a database for later retrieval. 
By doing this, V can do the location verification step in the moment that it finds appropriate. 
The CA mediates the communication between the DS and V to guarantee the anonymity of the users. 
A certified Verifier can ask for location proofs to the database where proofs are saved. 
By using **pseudonyms** for each mobile device, APPLAUS guarantees that the user’s privacy is protected, because it is not possible to link a LP directly to its owner. 
It is assumed that before using this system, mobile devices established contact with a CA that generates a certificate for the user’s public key.

One of the main advantages of APPLAUS is its ability to work without depending on the location infrastructure. 
By using a peer-to-peer approach between devices, a user’s device only has to find some other device that can give it a LP. 
The only step of the process where network connection is needed is when the LP is sent to the location proof Database Server. 
However, the system cannot always deal with collusion attacks. 
In APPLAUS system, the DS checks if there are other LPs generated from the same place, by any other pseudonyms as witnesses. 
If there are, but those pseudonyms did not generate any proof to A or B, the latter are assumed as possibly colluders and the generated LP is marked accordingly.
APPLAUS also relies on the number of users in the site. 
It has the information of how many users are at a particular site which can be used to find if a user is lying about not finding enough different witnesses.

