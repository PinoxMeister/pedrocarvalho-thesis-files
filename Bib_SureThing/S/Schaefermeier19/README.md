# Comments on Schaefermeier19

Title: Distances for WiFi Based Topological Indoor Mapping

Authors: Bastian Schaefermeier, Tom Hanika and Gerd Stumme

## Outline

1 Introduction  

2 Related Work  

3 Problem Statement  
  3.1 Task and requirement definition  
  3.2 Formal Problem Definition  
  3.3 Problem Decomposition  

4 Method  
  4.1 Motion Mode Segmentation  
  4.2 Segment Representation  
  4.3 Distance Calculation Between Segments  

5 Experiments  
  5.1 WiFi Data Preprocessing  
  5.2 Ground Truth Preprocessing  
  5.3 Discriminative Evaluation  
  5.4 Evaluation of Correlations  
  5.5 Visual Evaluation  
  5.6 Discussion  

6 Summary and Conclusions  

## Contribution
In mapping indoor locations using Wi-Fi signals, locations are often represented as likelihoods, dependent of the signal strength of the network. 
The authors of this work present a study of the different ways of measuring these likelihoods.

The contributions of this work are:
- This work is the first thorough study of various measures of distance between RSSI distributions.
- a simple method to group together RSSI measurements which are made at a single location when a smartphone is not moved.
- a real world office scenario experiment over five days. Participants in this experiment follow their normal behavior, in contrast to other research where participants are instructed to walk along predefined paths.


### Strengths
_What are the strengths of the publication?_
 
### Weaknesses
_What are the weak points in this publication?_ 

### Points of interest

RFID tags are used to establish ground truth for location.

Office scenario with approximately 250 hours of observations.

Dataset: https://www.kde.cs.uni-kassel.de/datasets
 

## See also

_(links to other publications)_


## Comparison

_Are these important and relevant for our work?_

_How do we distinguish from them?_


## Detailed Comments

_What else is noteworthy in the publication?_


## References

[1] M. Atzmueller and K. Hilgenberg. 2013. Towards Capturing Social Interactions
with SDCF: An Extensible Framework for Mobile Sensing and Ubiquitous Data
Collection. In Proceedings of the 4th International Workshop on Modeling Social
Media (MSM ’13). ACM, New York, NY, USA, Article 6, 4 pages.

[2] P. Bahl and V. N. Padmanabhan. 2000. RADAR: An In-Building RF-Based User
Location and Tracking System. In Proceedings IEEE INFOCOM 2000, The Conference on Computer Communications, Nineteenth Annual Joint Conference of the
IEEE Computer and Communications Societies, Reaching the Promised Land of
Communications, Tel Aviv, Israel, March 26-30, 2000. IEEE, 775–784.

[3] M. Basseville. 1989. Distance measures for signal processing and pattern recognition. Signal Processing 18, 4 (Dec. 1989), 349–369.

[4] A. Bhattacharyya. 1946. On a Measure of Divergence between Two Multinomial
Populations. Sankhya: The Indian Journal of Statistics 7, 4 (Juli 1946), 401–406.

[5] C. M. Bishop. 2006. Pattern Recognition in Machine Learning. Springer. page 123.

[6] R. J. G. B. Campello, D. Moulavi, and J. Sander. 2013. Density-Based Clustering
Based on Hierarchical Density Estimates.. In PAKDD (2) (Lecture Notes in Computer Science), Jian Pei, Vincent S. Tseng, Longbing Cao, Hiroshi Motoda, and
Guandong Xu (Eds.), Vol. 7819. Springer, 160–172.

[7] C. Cattuto, W. Van den Broeck, A. Barrat, V. Colizza, J.-F. Pinton, and A. Vespignani. 2010. Dynamics of person-to-person interactions from distributed RFID
sensor networks. PloS one 5, 7 (2010), e11596.

[8] M. Elhoushi, J. Georgy, A. Noureldin, and M. J. Korenberg. 2017. A Survey on
Approaches of Motion Mode Recognition Using Sensors. IEEE Trans. Intelligent
Transportation Systems 18, 7 (2017), 1662–1686.

[9] J. A. Hanley and B. J. McNeil. 1982. The meaning and use of the area under
a receiver operating characteristic (ROC) curve. Radiology 143, 1 (April 1982),
29–36. http://www.ncbi.nlm.nih.gov/pubmed/7063747

[10] S. He and S. G. Chan. 2016. Wi-Fi Fingerprint-Based Indoor Positioning: Recent Advances and Comparisons. IEEE Communications Surveys Tutorials 18, 1
(Firstquarter 2016), 466–490. https://doi.org/10.1109/COMST.2015.2464084

[11] E. Levina and P. Bickel. 2001. The Earth Mover’s distance is the Mallows distance:
some insights from statistics. In IEEE ICCV, Vol. 2. 251–256. http://ieeexplore.
ieee.org/articleDetails.jsp?arnumber=937632

[12] J. Lin. 1991. Divergence measures based on the Shannon entropy. IEEE Transactions on Information Theory 37, 1 (1991), 145 – 151.

[13] P. W. Mirowski, T. K. Ho, S. Yi, and M. MacDonald. 2013. SignalSLAM: Simultaneous localization and mapping with mixed WiFi, Bluetooth, LTE and magnetic
signals. In International Conf. on Indoor Positioning and Indoor Navigation, IPIN
2013. IEEE, 1–10. https://doi.org/10.1109/IPIN.2013.6817853

[14] P. W. Mirowski, H. Steck, P. Whiting, R. Palaniappan, M. MacDonald, and T. K.
Ho. 2011. KL-divergence kernel regression for non-Gaussian fingerprint based
localization.. In IPIN. IEEE, 1–10.

[15] P. W. Mirowski, P. Whiting, H. Steck, R. Palaniappan, M. MacDonald, D. Hartmann, and T. K. Ho. 2012. J. Location Based Services 6, 2 (2012), 81–100.

[16] G. Parmigiani, L. Y. T. Inoue, and H. F. Lopes. 2009. Decision Theory: Principles
and Approaches. Wiley Blackwell, 20. https://doi.org/10.1002/9780470746684

[17] H. Shin and H. Cha. 2010. Wi-Fi Fingerprint-Based Topological Map Building
for Indoor User Tracking. In 16th IEEE International Conference on Embedded
and Real-Time Computing Systems and Applications, RTCSA 2010. IEEE Computer
Society, 105–113. https://doi.org/10.1109/RTCSA.2010.23

[18] H. Wang, S. Sen, A. Elgohary, M. Farid, M. Youssef, and R. R. Choudhury. 2012. No
need to war-drive: unsupervised indoor localization.. In MobiSys, Nigel Davies,
Srinivasan Seshan, and Lin Zhong (Eds.). ACM, 197–210. http://dblp.uni-trier.
de/db/conf/mobisys/mobisys2012.html#WangSEFYC12

[19] M. Youssef and A. Agrawala. 2005. The Horus WLAN location determination
system. In MobiSys ’05: Proceedings of the 3rd international conference on Mobile
systems, applications, and services. ACM, New York, NY, USA, 205–218. http:
//portal.acm.org/citation.cfm?id=1067193

