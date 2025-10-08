# Analysis of location certification systems

## JF

Most of the location certification systems are inspired in the notion of LP given by Saroiu et al.. 
Nevertheless, earlier protocols, like Echo, tried to create this proof concept based on the time that two entities take to communicate with each other which can also be a good endorsement for a LP. 
The idea of having the users of the system working as witnesses for other users and certifying their location claims, is also a method used by multiple systems.

| System | Certification Type | Users as Witness | Ordering of Proofs |
|--------|--------------------|------------------|--------------------|
| Echo | Distance-based | No | No |
| APPLAUS | Proof-based | Yes | No |
| CREPUSCOLO | Proof-based | Yes | No |
| Khan et al. | Proof-based | Yes | No |
| OTIT | Proof-based | Not Specified | Yes |
| Javali et al. | Proof-based | No | No |

From all the presented systems, OTIT is the only one that deals with location provenance, being able to establish relations between proofs for the same user. 
Therefore, OTIT is the only presented system that is able to easily understand the path made by a user.

The differences between the three systems which have their users also behaving as witnesses to other users are presented in Table. 
Although these systems are inspired in the same concept of
location proof, each system has its own advantages and disadvantages. 
In APPLAUS and CREPUSCOLO the communication between user and witness is made in a direct way. 
This means that there is no intermediary in the communication, which makes it faster. 
Both of them make efforts to minimize collusion attacks, but cannot eliminate the attack in all cases. 

| System | Communication between Prover and Witness | Additional Entities | Resists Collusion |
|--------|------------------------------------------|---------------------|-------------------|
| APPLAUS | Direct | None | No |
| CREPUSCOLO | Direct | Token Provider | No |
| Khan et al. | Indirect | Location Authority | Yes |

Khan et al. adds an additional entity, a Location Authority, that is responsible to mediate the communication between user and witness, making this communication indirect. 
This feature is the one that also makes the system resistant to collusion attacks, when two entities try to collude to deceive the system.
