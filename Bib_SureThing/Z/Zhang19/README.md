# Comments on Zhang19

Title: DeepLoc: Deep Neural Network-based Telco Localization

Authors: Yige Zhang, Yu Xiao, Kai Zhao and Weixiong Rao

## Outline

1 Introduction  

2 Preliminaries  
  2.1 Measurement Record (MR)  
  2.2 Telco Localization

3 Problem Setting

4 Design of DeepLoc  
  4.1 CNN-based Single Point Localization  
  4.2 RecuLSTM-based Sequence Localization

5 Experiments  
  5.1 Experimental Setup  
  5.2 Baseline Study  
  5.3 Sensitivity Study  
  5.4 Visualization

6 Related Work

7 Conclusion


## Contribution

This work addresses localization using Telecom measurement data.
Telecom radio generates large quantities of data, that could be used for innovative location systems.

The contributions of this work are:
- Deep Neural Network of spatiotemporal knowledge from Telco measurement record data for Telco localization.
- 


### Strengths

Detailed explanation of Telecom measurement record data.
Datasets gathered on 3 major locations in China.
 
### Weaknesses
_What are the weak points in this publication?_ 

### Points of interest

System creates a grid based on GPS locations.
Dataset is annotated with GPS coordinates.

Prototype developed in Android.
Possible starting point for other works using GSM networks.

_(something else that may be useful)_
 

## See also

_(links to other publications)_


## Comparison

_Are these important and relevant for our work?_

_How do we distinguish from them?_


## Detailed Comments

_What else is noteworthy in the publication?_

## References

[1] Google maps for mobile. http://www.google.com/mobile/maps.

[2] R. A. Becker, R. Cáceres, K. Hanson, S. Isaacman, J. M. Loh, M. Martonosi,
J. Rowland, S. Urbanek, A. Varshavsky, and C. Volinsky. Human mobility
characterization from cellular network data. Commun. ACM, 56(1):74–82, 2013.

[3] R. A. Becker, R. Cáceres, K. Hanson, J. M. Loh, S. Urbanek, A. Varshavsky, and
C. Volinsky. A tale of one city: Using cellular network data for urban planning.
IEEE Pervasive Computing, 10(4):18–26, 2011.

[4] C. Costa andD. Zeinalipour-Yazti. Telco big data: Current state&future directions.
In IEEE MDM 2018, pages 11–14, 2018.

[5] Y. Huang, W. Rao, F. Zhu, N. Liu, M. Yuan, J. Zeng, and H. Yang. Experimental
study of telco localization methods. In IEEE MDM 2017, pages 299–306, 2017.

[6] M. Ibrahim and M. Youssef. A hidden markov model for localization using
low-end GSM cell phones. In IEEE ICC 2011, pages 1–5. IEEE, 2011.

[7] M. Ibrahim and M. Youssef. Cellsense: An accurate energy-efficient GSM
positioning system. IEEE Trans. Vehicular Technology, 61(1):286–296, 2012.

[8] T. Kieu, B. Yang, and C. S. Jensen. Outlier detection for multidimensional time
series using deep neural networks. In IEEE MDM 2018, pages 125–134. IEEE, 2018.

[9] lames J. Caffery and G. L. Stuber. Overview of radiolocation in cdma cellular
systems. IEEE Communications Magazine, 36(4):38–45, Apr. 1998.

[10] I. Leontiadis, A. Lima, H. Kwak, R. Stanojevic, D. Wetherall, and K. Papagiannaki.
From cells to streets: Estimating mobile paths with cellular-side data. In
A. Seneviratne, C. Diot, J. Kurose, A. Chaintreau, and L. Rizzo, editors, ACM
CoNEXT 2014, pages 121–132. ACM, 2014.

[11] R. Margolies, R. A. Becker, S. D. Byers, S. Deb, R. Jana, S. Urbanek, and C. Volinsky.
Can you find me now? evaluation of network-based localization in a 4g LTE
network. In IEEE INFOCOM 2017, pages 1–9, 2017.

[12] N. Patwari, J. N. Ash, S. Kyperountas, A. O. Hero, R. L. Moses, and N. S. Correal.
Locating the nodes: cooperative localization in wireless sensor networks. IEEE
Signal Processing Magazine, 22(4):54–69, 2005.

[13] A. Ray, S. Deb, and P. Monogioudis. Localization of LTE measurement records
with missing information. In IEEE INFOCOM 2016, pages 1–9, 2016.

[14] X. Shi, Z. Chen, H.Wang, D. Yeung,W.Wong, andW.Woo. Convolutional LSTM
network: A machine learning approach for precipitation nowcasting. In C. Cortes,
N. D. Lawrence, D. D. Lee, M. Sugiyama, and R. Garnett, editors, NIPS 2015, pages
802–810, 2015.

[15] I. Sutskever, O. Vinyals, and Q. V. Le. Sequence to sequence learning with neural
networks. In Z. Ghahramani, M. Welling, C. Cortes, N. D. Lawrence, and K. Q.
Weinberger, editors, NIPS 2014, pages 3104–3112, 2014.

[16] S. Swales, J. Maloney, and J. Stevenson. Locating mobile phones and the us
wireless e-911 mandate. In Novel Methods of Location and Tracking of Cellular
Mobiles and Their System Applications (Ref. No. 1999/046), IEE Colloquium on,
pages 2–1. IET, 1999.

[17] R. M. Vaghefi, M. R. Gholami, and E. G. Ström. Rss-based sensor localization with
unknown transmit power. In IEEE ICASSP 2011, pages 2480–2483. IEEE, 2011.

[18] H. Wu, Z. Chen, W. Sun, B. Zheng, and W. Wang. Modeling trajectories with
recurrent neural networks. In IJCAI 2017, pages 3083–3090, 2017.

[19] H. Wu, W. Sun, B. Zheng, L. Yang, and W. Zhou. CLSTERS: A general system for
reducing errors of trajectories under challenging localization situations. IMWUT,
1(3):115:1–115:28, 2017.

[20] S. Yao, S. Hu, Y. Zhao, A. Zhang, and T. F. Abdelzaher. Deepsense: A unified
deep learning framework for time-series mobile sensing data processing. In
R. Barrett, R. Cummings, E. Agichtein, and E. Gabrilovich, editors, WWW 2017,
pages 351–360. ACM, 2017.

[21] Z. Yuan, X. Zhou, and T. Yang. Hetero-convlstm: A deep learning approach to
traffic accident prediction on heterogeneous spatio-temporal data. In Y. Guo and
F. Farooq, editors, ACM SIGKDD 2018, pages 984–992. ACM, 2018.

[22] C. Zhang, P. Patras, and H. Haddadi. Deep learning in mobile and wireless
networking: A survey. CoRR, abs/1803.04311, 2018.

[23] Y. Zhang, W. Rao, and Y. Xiao. Deep neural network-based telco outdoor
localization. In Proceedings of the 16th ACM Conference on Embedded Networked
Sensor Systems, SenSys 2018, Shenzhen, China, November 4-7, 2018, pages 307–308,
2018.

[24] K. Zhao, M. Musolesi, P. Hui, W. Rao, and S. Tarkoma. Explaining the power-law
distribution of human mobility through transportation modality decomposition.
Scientific reports, 5:9136, 2015.

[25] P. Zhao, C. Zhang, Y. Huang, W. Rao, F. Zhu, N. Liu, J. Geng, M. Yuan, and
J. Zeng. Demo abstract: Telco localization techniques. In 2017 IEEE Conference on
Computer Communications Workshops, INFOCOM Workshops, Atlanta, GA, USA,
May 1-4, 2017, pages 970–971, 2017.

[26] Y. Zheng, L. Capra, O. Wolfson, and H. Yang. Urban computing: Concepts,
methodologies, and applications. ACM TIST, 5(3):38:1–38:55, 2014.

[27] F. Zhu, C. Luo, M. Yuan, Y. Zhu, Z. Zhang, T. Gu, K. Deng, W. Rao, and J. Zeng.
City-scale localization with telco big data. In ACM CIKM 2016, pages 439–448,
2016.
