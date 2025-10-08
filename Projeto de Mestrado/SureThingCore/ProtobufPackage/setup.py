import setuptools

with open("README.md", "r") as fh:
    long_description = fh.read()


setuptools.setup(
     name='surething-proto',  
     version='1.0.3',
     scripts=[] ,
     author="SureThing",
     author_email="miguel.francisco1998@gmail.com",
     description="SureThing Protobuf Python classes package",
     long_description=long_description,
   long_description_content_type="text/markdown",
     url="",
     packages=['surething'],
     classifiers=[
         "Programming Language :: Python :: 3",
         "License :: OSI Approved :: MIT License",
         "Operating System :: OS Independent",
     ],
 )