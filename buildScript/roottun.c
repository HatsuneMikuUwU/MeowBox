#include <errno.h>
#include <fcntl.h>
#include <linux/if.h>
#include <linux/if_tun.h>
#include <stddef.h>
#include <stdio.h>
#include <string.h>
#include <sys/ioctl.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/sysmacros.h>
#include <sys/un.h>
#include <unistd.h>

int main(int argc, char **argv) {
    if (argc < 3) {
        fprintf(stderr, "usage: %s <tun_name> <abstract_socket_name>\n", argv[0]);
        return 2;
    }
    const char *tun_name = argv[1];
    const char *sock_name = argv[2];

    if (access("/dev/net/tun", F_OK) != 0) {
        mkdir("/dev/net", 0755);
        mknod("/dev/net/tun", S_IFCHR | 0666, makedev(10, 200));
        chmod("/dev/net/tun", 0666);
    }

    int tun_fd = open("/dev/net/tun", O_RDWR | O_CLOEXEC);
    if (tun_fd < 0) {
        perror("open /dev/net/tun");
        return 1;
    }

    struct ifreq ifr;
    memset(&ifr, 0, sizeof(ifr));
    ifr.ifr_flags = IFF_TUN | IFF_NO_PI;
    snprintf(ifr.ifr_name, IFNAMSIZ, "%s", tun_name);
    if (ioctl(tun_fd, TUNSETIFF, &ifr) < 0) {
        perror("ioctl TUNSETIFF");
        close(tun_fd);
        return 1;
    }

    int sock = socket(AF_UNIX, SOCK_STREAM, 0);
    if (sock < 0) {
        perror("socket");
        close(tun_fd);
        return 1;
    }

    struct sockaddr_un addr;
    memset(&addr, 0, sizeof(addr));
    addr.sun_family = AF_UNIX;
    size_t name_len = strlen(sock_name);
    if (name_len + 1 >= sizeof(addr.sun_path)) {
        fprintf(stderr, "socket name too long\n");
        close(sock);
        close(tun_fd);
        return 1;
    }
    addr.sun_path[0] = '\0';
    memcpy(addr.sun_path + 1, sock_name, name_len);
    socklen_t addr_len = (socklen_t)(offsetof(struct sockaddr_un, sun_path) + 1 + name_len);

    if (connect(sock, (struct sockaddr *)&addr, addr_len) < 0) {
        perror("connect");
        close(sock);
        close(tun_fd);
        return 1;
    }

    char buf[1] = {1};
    struct iovec iov = { .iov_base = buf, .iov_len = sizeof(buf) };
    char cmsg_buf[CMSG_SPACE(sizeof(int))];
    memset(cmsg_buf, 0, sizeof(cmsg_buf));

    struct msghdr msg;
    memset(&msg, 0, sizeof(msg));
    msg.msg_iov = &iov;
    msg.msg_iovlen = 1;
    msg.msg_control = cmsg_buf;
    msg.msg_controllen = sizeof(cmsg_buf);

    struct cmsghdr *cmsg = CMSG_FIRSTHDR(&msg);
    cmsg->cmsg_level = SOL_SOCKET;
    cmsg->cmsg_type = SCM_RIGHTS;
    cmsg->cmsg_len = CMSG_LEN(sizeof(int));
    memcpy(CMSG_DATA(cmsg), &tun_fd, sizeof(int));

    if (sendmsg(sock, &msg, 0) < 0) {
        perror("sendmsg");
        close(sock);
        close(tun_fd);
        return 1;
    }

    close(sock);
    close(tun_fd);
    return 0;
}
