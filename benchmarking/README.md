# learnlib-benchmarking

**learnlib-benchmarking** is a docker-based microservice that allows you to benchmark and compare your own learning and testing algorithms with state-of-the-art algorithms implemented in LearnLib. 
Offering an HTTP interface for communication, it can easily interact with custom implementations across various programming languages and operating systems.
By unifying the data collection process it provides a standardized way to collect performance data and allow for fair comparisons between existing and novel algorithms. 


## Usage

For information on how to use the service, simply start the docker container, bind its internal port (`8080` by default) to a port of your liking, and visit `http://localhost:<YOUR_CHOSEN_PORT>`.
The service ships a swagger-ui front page which allows you to browse the available endpoints and read the documentation on their interaction contracts.
More importantly, the service also exposes an `openapi.json` specification which you can use to automatically generate controllers and data type definitions for the programming language of your choice to conveniently interact with the service.


## Configuration

The docker image allows for three main configurations:

* `-v /path/to/folder:/app/data` allows you to mount `/path/to/folder` as the data directory of the service.
  This folder holds the database of the service and allows you to store information between multiple sessions of the service.
  Alternatively, you can also create a named container and use docker's internal storage layer to persist data between sessions.
  For more information on this, refer to the docker documentation.
* `-v /path/to/folder:/app/systems` allows you to mount `/path/to/folder` as the source directory of systems to benchmark.
  This enables you to make custom models available to the functionality of the service.
  Upon starting the container, the service will scan the provided folder and list all the models it finds.
  If not specified, the service will use an internal set of dummy models.
* `-e JAVA_TOOL_OPTIONS="..."` allows you to specify additional arguments the JVM process of the service.
  This may include technical configuration (such as maximum memory usage, etc.) but also application specific configuration such as specific AutomataLib or LearnLib related settings (e.g., log level, etc.).
