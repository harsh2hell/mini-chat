package com.minichat;

import java.io.File;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.util.Collections;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/** Starts Tomcat from code, so the project runs without installing a server. */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

        if (isPortInUse(port)) {
            System.err.println("Port " + port + " is already in use. Mini Chat may be running in another terminal.");
            System.err.println("Press Ctrl+C there, then try again.");
            System.exit(1);
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("build/tomcat").getAbsolutePath());
        tomcat.setPort(port);
        // 0.0.0.0 accepts other devices on the same Wi-Fi. 127.0.0.1 accepts only this computer.
        tomcat.getConnector().setProperty("address", System.getenv().getOrDefault("HOST", "0.0.0.0"));

        Context app = tomcat.addWebapp("", new File("src/main/webapp").getAbsolutePath());

        // Let Tomcat find our compiled @WebServlet, @WebFilter and @WebListener classes.
        WebResourceRoot resources = new StandardRoot(app);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("build/classes/java/main").getAbsolutePath(), "/"));
        app.setResources(resources);

        tomcat.start();
        if (!app.getState().isAvailable()) {
            System.err.println("Mini Chat could not start. See the log above.");
            System.exit(1);
        }
        System.out.println("Mini Chat is running at http://localhost:" + port);
        if (!"127.0.0.1".equals(System.getenv("HOST"))) {
            printWifiAddresses(port);
        }
        tomcat.getServer().await();
    }

    private static boolean isPortInUse(int port) {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            return true;
        } catch (IOException e) {
            return false; // nothing answered, so the port is free
        }
    }

    /** Prints the address to open on phones and laptops on the same Wi-Fi. */
    private static void printWifiAddresses(int port) throws SocketException {
        for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!network.isUp() || network.isLoopback() || network.isPointToPoint()) {
                continue;
            }
            for (InetAddress address : Collections.list(network.getInetAddresses())) {
                if (address instanceof Inet4Address && !address.isLinkLocalAddress()) {
                    System.out.println("On the same Wi-Fi, open http://" + address.getHostAddress() + ":" + port);
                }
            }
        }
    }
}
