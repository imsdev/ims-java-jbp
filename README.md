# ims-java-jbp

## Getting Started
In this sample program, you will set up an IMS JBP dependent region that can run a Java application that uses IMS type-2 drivers.

### Prerequisites
To complete this sample program in your environment, you will need the following software:
* Java 17 or later (on z/OS)
* Visual Studio Code

You also need to understand how to work with the following software: 
* Java programming: Beginner
* SQL: Beginner
* z/OS: Intermediate 
* IMS: Intermediate

### Download the ims-java-jbp from GitHub
Download the ims-java-jbp project by clicking the **Clone or Download button** and then select **Download ZIP**. 

## Part one: Creating a PSB for your Java Batch Processing Region

### What you'll need
* Access to z/OS (3270 connection or Zowe Explorer) 
* RACF read authority on SMP/E installed IMS libraries
* RACF update authority on the high-level qualifiers (HLQs) that you are using for the IMS instance libraries


### Step one: Create a PSB

1. Create a PSB for your JBP region to use. You can find the PSB under ***ims-java-jbp->part-one-files->JBPPARTS.txt*** 

2. Copy this file over to your system to your PSBSRC data set or wherever you want to keep your PSB sources.

3. Your PSB will need to be using a version on DI21PART with populated field metadata for each segment. Otherwise you will need to point to another DBD with access to the parts database and populated field metadata for this lab to work.
   
    You might notice that the parameter "LANG=JAVA" is shown at the bottom of this job. This parameter is required for applications using this PSB that are running
in a JBP region.

4. Now that the PSB has been copied onto your system, run your PSBGEN job.

    If you do not already have a PSBGEN job on your system, there is a sample job called ***PSBGEN.txt*** under the ***part-one-files*** directory.

    **Important:** Several lines in this job are marked to have a HLQ supplied before the job can be run. Correct these lines before moving the file to your system.

If your PSBGEN runs with CC=0000 and a JBPPARTS member was added to your PSBLIB data set, you are ready to move on to the next step.


### Step two: Run an ACBGEN and populate the IMS catalog

Lastly, you will need to run an ACBGEN and populate the catalog with your new PSB.

To accomplish this you will be running a DFS3UACB job, this will handle your ACBGEN and catalog population in a single job.

You can find a sample job under called ***DFS3UACB*** under the ***part-one-files*** directory.

**Important:** Just like the previous jobs, several marked lines in the job needs information replaced before the job can be run. Correct the job before copying the file to your system.

If your job completes with CC=0000, and a JBPPARTS member has been added to your ACBLIB, then you are ready to move on to the next step.

### Step three: Ensure that the PSB is ready to use

There are still a few more things you will need to do for your PSB to be ready to use.

1. Enter the IMPORT type-2 command to IMS to import the PSB into the catalog:

```
IMPORT DEFN SOURCE(CATALOG) NAME(JBPPARTS)
```   

2. Enter the CREATE type-2 command:

```
CREATE PGM NAME(JPBPARTS) LIKE(RSC(DFSIVP67)).   
```

These commands allow IMS resources to use the DBD and PSB.

3. To verify that the commnands worked properly, issue the QUERY command to see the PSB:

```
QUERY PGM NAME(JBPPARTS) SHOW(ALL)
```


You should now see the PSB that you created and the LRgnType value should be JBP.

![PSB Check](https://github.com/imsdev/ims-java-jbp/blob/68106335014295e5491d365df4c69aa328588a25/part-one-files/PsbCheck.png "PSB Check")


If your query fails or your LRgnType value is not JBP, ensure that you followed the previous steps properly.

Congratulations! Your PSB is now ready to be used by your JBP region. 

## Part two: Writing your Java program

### What you'll need
* Visual Studio Code
* Required extensions: Project Manager for Java and Java Extension Pack 


For this sample program, you will write a simple Java program that can pass a single query against a database.

Just like you would with a distributed Java program, you will use the IMS Universal drivers.

Writing this program is slightly different than how you would write it for a distributed program.


### Step one: Set up your environment

1. Navigate to **ims-java-jbp->part-two-files**.

2. Open the **java/sample** folder in a new VsCode window. This project has been already setup as a maven project and will automatically configure itself.

You are now ready to start writing your application.

### Step two: Create an IMS application

The Java program that you will work with is under ***java/sample->src->JBPPARTS.java***.

1. Since the application will be running native to IMS, create a type-2 connection by locating the function: *createAnImsConnection()*.

2. Under the *driverType == 2* conditional statement, add these lines to create your connection object:

```
IMSDataSource ds = new IMSDataSource();
ds.setDriverType(driverType);
ds.setUser("MYUSER");
ds.setPassword("PASSWORD");
ds.setDatabaseName("JBPPARTS");
connection = ds.getConnection();
```
Since DI21PART only contains keys, additional field data will be supplied using local metadata. This will be 
contained in JBPPARTS.xml and DI21PART.xml.

These files can be found under **part-two-files->java->sample->resources**
**Be sure to provide your system's user name and password.**

Then the application will create and handle the input and output messages.

3. To create the JBP application, navigate to the function *executeNativeApplication()*.

4. Create a Type-2 connection object.

```
Connection connection = createAnImsConnection(2);
```

5. Navigate to the sql String variable and replace the text in the double quotation marks with your own SQL statement, for example: 

```
String sql = "SELECT * FROM DBPCB01.PARTROOT";
```

The next four lines will process the statement and retreive the output metadata from IMS.

6.  This code will display everything that was retreived from the query.

```
System.out.println("\nDisplaying query results");
while (rs.next()) {
    for (int i = 1; i <= colCount; i++) {
        System.out.println(rsmd.getColumnName(i) + ": " + rs.getString(i));
    }
    System.out.println();
}
```
 
Congratulations! You created a sample application. You can add more code to your application if you want.

### Step three: Export your application


1. Export your application as a JAR file. This allows the application to be in a usable format for the JBP region.

    a. In the Java Projects drop down, select the "|->" logo. Select JBPPARTS as your main class. You will now have a JAR file called JBPPARTS.jar.

You are now ready to set up your environment for a JBP.

## Part three: Setting up your JBP environment

### Requirements
* 3270 Client/Zowe Explorer
* FTP enabled on z/OS or Zowe Explorer
* Access to OMVS

### Step one: Set up the directory and files

For your Java program to run, you must add the IMS Universal drivers and JBPPARTS.jar to your environment.

**IMSUDB.jar**

This is your IMS Universal driver. This will allow you create a local, type-2 connection to the database that you will be working with.

**JBPPARTS.jar**

This is your program JAR from the last step. This must be placed on your system for your JBP region to access it.

***

1. Create a USS directory to store the files.

    a. Using either z/OS, FTP, or Zowe Explorer, create a folder containing a pgm folder for your Java program (JBPPARTS.jar), and a lib folder for all of the JAR files that your program will be using.

    b. Use an FTP client or Zowe Explorer to transfer all of the files under **part-three-files->jars** into your *lib* folder and transfer your program JAR into the bin folder that was just created.

## Step two: Set up the environment

There are three PROCLIB members that must be modified for your JBP program to run: DFSJVMMS, DFSJVMEV, and DFSJVMAP.

**DFSJVMMS**

This member serves as your Java classpath. 

1. Specify any JAR files that are included in your classpath in the first section of this member.

2. Specify the path to your program JAR that was made in the last step.

3. In the second section of this member, specify your JVM options.

The following example shows the DFSJVMMS member:
D
```
 -Djava.classpath=>                                                                                                                                               
 /u/ibmuser/ims/java/bin/imsudb.jar:>                                    
 /path/to/yourJavaApp.jar                       
 *                                                                     
 *                                                                     
 ********************************************************************  
 * JVM options for heap size tuning.                                   
 ********************************************************************  
 -Dibm.jvm.events.output=stdout                                        
 -Xgcpolicy:gencon                                                     
 -Xmx200m                                                              
 -Xmx128m                                                              
 -Xms100m                                                              
 -Xmnx60m                                                              
 -Xmns20m                                                              
 -Xdump:java+heap+system:events=throw,filter=java/lang/OutOfMemoryError
 *      
```

**DFSJVMEV**

1. Specify the location of your Java installation, specifically the lib, bin, and j9vm directories.
   
2. Specify the path to libT2DLI_64.so.

The following example shows the DFSJVMEV member:

```
********************************************************************** 
* Specify the location of Java native code (libT2DLI.so and            
* libT2DLI_64.so) and Java Virtual Machine (JVM) installation.         
*                                                                      
* Note: If you need to add another path, the previous line should have 
* ':' to separate the paths and '>' as the continuation character.     
********************************************************************** 
LIBPATH=>                                                              
/usr/lpp/java/J17.0_64/bin:>                                           
/usr/lpp/java/J17.0_64/lib/j9vm:>                                      
/usr/lpp/java/J17.0_64/lib:>                                                     
/path/to/libT2dli_64.so                                     
*     
```

**DFSJVMAP**

This proclib member maps your java program to the PSB resource we defined to IMS. 

1. Use the left side of the equal sign to specify your PSB name and the right side with be the path to your .class file 
in your Java application's .jar file. 

For this sample program, you will only need to add the line below to your proclib member.

```
********************************************************************** 
* Test IMS JBP Program                                                 
********************************************************************** 
JBPPARTS=com/ibm/jbp/sample/JBPPARTS     
```

Congratulations! You have successfully set up your Java environment.

## Step three: Create a job to start your JBP environment

1. Under *part-three-files->jobs*, find a file named ***DFSJBP.txt***. 

    This job has some lines that must be modified for it to run in your environment. Those lines are marked. For more information on this procedure, see the [DFSJBP procedure documentation](https://www.ibm.com/docs/en/ims/latest?topic=environments-dfsjbp-procedure)

2. In the first step that calls the DFSJBP proc, replace ***IMSID*** with your IMSID. The other default parameters will likely work for this sample program.  

**Note that the JVM parm is set to JVM=64. If you use a version of Java that supports 31-bit instructions (Java 8 and earlier), this parameter can be set to 31 or 3164 (mixed mode)** 
**to allow for interoperability with other 31-bit applications.**

1. Do not change the the JBPRGN exec section. All of the parms specified in the last step will be passed through to this statement.

2. Replace the HLQs with your IMS HLQ in the STEPLIB and PROCLIB statements.

3. Specify STDOUT and STDERR along with the other SYSOUT DD statements. These will need to be specified in order for you to see 
the output for your Java application.

The last step in this JCL runs the DFSJBP proc and replaces the MBR and PSB parms with our PSB name and the name of our Java program *.jar file.


4. After all the lines marked for replacement are corrected, copy this file to your system and your job is ready to submit.

## Step four: Start your JBP region

Starting your JBP region is as simple as submitting the job that you just made.

By viewing the STDOUT section of your job output, you can see the output from your application's select statement.

If you see errors, the STDOUT and STDERR segments can provide more information about how to correct the issues. 

****

Congratulations! You have successfully created a JBP region.

In the next sample program you will modify this application to run in a JMP region and leverage Message Queue objects to make a conversational Java program.
