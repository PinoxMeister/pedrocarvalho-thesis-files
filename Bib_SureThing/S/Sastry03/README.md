# Comments on _Sastry03_: _paper title_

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


Early approaches to provide location verification were many times based on measuring the latency between two different entities.

One example of this approach is the Echo protocol, proposed by Sastry et al. [23]. 
This protocol was designed to give users the ability to prove that they are in a specific location, without having to deal with complicated problems related to infrastructures or to the distribution of cryptographic keys to every user that wants to use a specific service.

Echo is based on the time that a Verifier V and a Prover P take to exchange messages between them.
Figure 3.1 presents the messages exchanged between V and P during the protocol. 

The simplest case to understand this protocol is the following: consider that we have a circular room and we have V in the center. 
V will then create a circular region R, that covers up all the room area. A prover P comes to the room and wants to show to V that he is really in there, so he sends to V his location L. When V receives this message, it will respond to P with a random generated nonce N. 
After receiving N, P will simply re-transmit it to V. 
The latter will accept that L is inside R only if the time between sending the nonce to P and receiving his answer is less or equal to a given calculated value. 
So, it is guaranteed that P is in R if the time that he takes to exchange messages with V does not exceed the defined limit.
If it does, it means that P is more than d(V,L) meters from V (therefore, outside the room). 
The nonce exchanged between V and P prevents the latter from anticipating his answer, because he cannot guess the correct value of N. 

However, processing delay has to be taken into account. 
If we consider some delay for computing and checking the exchanged nonce between V and P, V will need to shrink the
area R. 
The shrinkage measure is directly proportional to the processing delay that has to be previously known. 
By doing this, the protocol can reject some correct claims (for example, from the border of the circle), but it will continue to never accept malicious or wrong claims.
Another issue of this solution is related to the area that the protocol wants to cover. 
In the previous example, we presented a simple case, where a single verifier can occupy all of the circular room area.
If we have an irregular shaped room, like in Figure 3.2, multiple verifiers would be needed to have full coverage. 
Each of the verifiers will compute its maximum circle inside the room and if well distributed,
the conjunction of circles from all verifiers can fill up the entire room or at least, a big share of it. 
As illustrated in Figure 3.2, one verifier would not be enough to have full coverage of the hexagonal room.
The main advantage of this kind of methods is their *simplicity*, because they do not need to work with cryptographic mechanisms or to rely on pre-available infrastructure. 
However, like presented before, not all correct claims are accepted, depending on how well the space is covered. 
This solution is also not scalable, because for very large spaces we will need multiple verifiers.
