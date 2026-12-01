module jreadify.cli {
    requires jreadify.core;
    requires commons.cli;
    requires org.slf4j;
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    requires java.desktop;

    opens jreadify.cli to spring.core, spring.beans, spring.context;
}
