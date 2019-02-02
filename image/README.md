# CentOS 7. VirtualBox Image

The following directory contains a currated list of VirtualBox images to deploy,
or be used as development base for specific server implementations.

## Base Image - `igplus.bnss.kth.se`
The base image is a barebones CentOS install with additional network debugging tools
+ iperf3
+ hping3
+ net-tools (ifconfig, route, arp)
+ tcpdump
+ netcat

The base image only set up for a single root user, please avoid using the root user other than
installing and configuring the system. Refer to `adduser` command to create service specific 
users with limited permission set.

### `root` user
```sh
username: root
password: f115d4e9A4
```
**NOTE**: The password is generated based on the md5sum of the hostname, taken the last 10 
digits and capitalizing every 3rd digit.

```
$ echo "igplus.bnss.kth.se" > password
$ md5sum password
d06c6ce6ef195fce4f5649f115d4e9a4  password
```

## Naming convention
Each image should have the name of the host, i.e.: the base image is called `igplus.bnss.kth.se.ova`,
and a CA specific image could have the name `ca.igplus.bnss.kth.se.ova`.

## Password convention
+ never use the same password for any user as the `root` user
+ if possible use reproducable password name, (i.e. hash of a file you plan to keep)

