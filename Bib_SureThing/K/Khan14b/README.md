# Comments on _Khan14a_: _OTIT: Towards Secure Provenance Modeling for Location Proofs_

Authors: _author names_

Reviewers: _JF_


## Contribution
_What are the major issues addressed in this publication?_

Location provenance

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

In some cases, it is not only important to prove that a user was at a given place, at a given time, but it is also relevant to know the history of locations for a user over a given time window (location provenance).
We cannot look at a location proof separately from the others, because now, for example, chronological
order between them is important.
Consider the case where in a given competition, athletes have to go through different checkpoints,
in a given order. 
Each time an athlete reaches a checkpoint, a location proof is generated. Knowing if
the user went through all checkpoints is not enough because a verifier would need to know the order
in which the athlete visited them. 
So, it will request all the proofs generated in the time frame of the
competition. 

Khan et al. introduced **OTIT**, a model that addresses several methods to solve this type of problem, where location provenance is important. They introduced new requirements for this type of location proofing systems, like chronological order preservation and proof subset verification,
since the user may want to show only a part of his ordered location proofs acquired in the past, instead
of showing them all. 

Khan et al. describe methods to create and store ordered location proofs, as
for example Bloom filters or hash chains.

A Bloom filter is a probabilistic data structure used to decide whether an element is part of a set.

An hash chain is the successive application of an hashing function to data. The hash of the proof i is used when calculating
the hash for the proof i + 1