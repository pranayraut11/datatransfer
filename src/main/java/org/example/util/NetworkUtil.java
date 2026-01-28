package org.example.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.*;
import java.util.*;

public class NetworkUtil {
    private static final Logger logger = LoggerFactory.getLogger(NetworkUtil.class);

    /**
     * Get the local IP address of the machine
     * Prioritizes common LAN interfaces (en0, eth0, wlan0) over VPN/Docker
     */
    public static String getLocalIpAddress() {
        try {
            // Preferred interface names (in order of priority)
            String[] preferredInterfaces = {"en0", "en1", "eth0", "eth1", "wlan0", "wlan1", "Wi-Fi"};

            // First, try to get IP from preferred interfaces
            for (String preferredName : preferredInterfaces) {
                NetworkInterface ni = NetworkInterface.getByName(preferredName);
                if (ni != null && ni.isUp() && !ni.isLoopback()) {
                    String ip = getIPFromInterface(ni);
                    if (ip != null && !ip.isEmpty()) {
                        logger.debug("Found IP {} on interface {}", ip, preferredName);
                        return ip;
                    }
                }
            }

            // If no preferred interface found, try all interfaces
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();

                // Skip loopback and inactive interfaces
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }

                // Skip Docker, VPN, and virtual interfaces
                String name = networkInterface.getName().toLowerCase();
                if (name.contains("docker") || name.contains("veth") || name.contains("br-") ||
                    name.contains("vlan") || name.startsWith("utun")) {
                    continue;
                }

                String ip = getIPFromInterface(networkInterface);
                if (ip != null && !ip.isEmpty()) {
                    logger.debug("Found IP {} on interface {}", ip, networkInterface.getName());
                    return ip;
                }
            }
        } catch (SocketException e) {
            logger.error("Failed to get local IP address", e);
        }

        // Fallback to localhost
        logger.warn("Could not determine local IP, falling back to localhost");
        return "127.0.0.1";
    }

    /**
     * Extract IPv4 address from a network interface
     */
    private static String getIPFromInterface(NetworkInterface ni) {
        try {
            Enumeration<InetAddress> addresses = ni.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress address = addresses.nextElement();

                // Get IPv4 address only
                if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                    return address.getHostAddress();
                }
            }
        } catch (Exception e) {
            logger.error("Error getting IP from interface {}", ni.getName(), e);
        }
        return null;
    }

    /**
     * Get the hostname of the machine
     */
    public static String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            logger.error("Failed to get hostname", e);
            return "localhost";
        }
    }

    /**
     * Test if a connection to a specific host and port is available
     */
    public static boolean testConnection(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 5000);
            return true;
        } catch (Exception e) {
            logger.debug("Connection test failed for {}:{}", host, port, e);
            return false;
        }
    }

    /**
     * Get all available network interfaces with their IP addresses
     */
    public static Map<String, String> getAllNetworkInterfaces() {
        Map<String, String> interfaces = new LinkedHashMap<>();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface ni = networkInterfaces.nextElement();

                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }

                String name = ni.getName();
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (address instanceof Inet4Address) {
                        interfaces.put(name, address.getHostAddress());
                    }
                }
            }
        } catch (SocketException e) {
            logger.error("Failed to get network interfaces", e);
        }

        return interfaces;
    }
}
