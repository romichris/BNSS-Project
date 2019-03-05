''' ShareD - Module that contains file linking logic '''

import os
from syslog import syslog, LOG_ERR

import config

class Linker(object):
    def __init__(self):
        self.root = './'
        self.users = []

    @staticmethod
    def default():
        l = Linker()
        l.root = config.ROOT
        l.users = config.USERS
        return l

    def createlink(self, user, source):
        if user not in self.users:
            syslog(LOG_ERR, f"link create: unregistered user: {user}")
            return
        if not os.path.isfile(source):
            syslog(LOG_ERR, f"link create: source is not a file: {source}")
            return

        fname = os.path.basename(source)
        os.symlink(source, self.root + user + '/' + fname)

    def removelink(self, user, source):
        if user not in self.users:
            syslog(LOG_ERR, f"unregistered user: {user}")
            return
        fname = os.path.basename(source)
        dest = self.root + user + '/' + fname
        if os.path.islink(dest):
            if os.path.realpath(dest) != source:
                syslog(LOG_ERR, f"link remove: detination is not symlink: {dest}")
                return
            os.remove(dest)

    def update(self, event):
        (op, user, source) = event
        if op == '+':
            self.createlink(user, source)
        elif op == '-':
            self.removelink(user, source)
        else:
            syslog(LOG_ERR, "link update: invalid operation")
