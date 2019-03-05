''' ShareD - Module containing metafile handling logic '''

import inotify.adapters
from syslog import syslog, LOG_ERR

import config

class MetaMonitor(object):
    ''' Monitor list of shared metafiles '''
    def __init__(self):
        self.root = './'
        self.meta = ''
        self.metafiles = {}
        self.monitor = inotify.adapters.Inotify()

    def __ignore(self, etype):
        if 'IN_CLOSE_WRITE' == etype:
            return False
        return True

    def setrootdir(self, rootDir):
        self.root = rootDir

    def setmeta(self, metafile):
        self.meta = metafile

    def adduser(self, user):
        if self.metafiles.get(user) is None:
            self.metafiles[user] = self.root + user + '/' + self.meta

    def addusers(self, users):
        for user in users:
            self.adduser(user)

    @staticmethod
    def default():
        m = MetaMonitor()
        m.setrootdir(config.ROOT)
        m.setmeta(config.META_FILE)
        m.addusers(config.USERS)
        return m

    def watch(self, handler):
        if not callable(handler):
            raise ValueError('event handler is not callable')
        for metafile in self.metafiles.values():
            self.monitor.add_watch(metafile)

        for event in self.monitor.event_gen(yield_nones=False):
            (_h, etypes, path, _f) = event
            for etype in etypes:
                if not self.__ignore(etype):
                    handler(path)

def parse(path):
    ''' parse first (prepended) life of ShareD metafile '''
    with open(path, 'r') as metafile:
        newentry = metafile.readline().strip()
        op = newentry[0]
        newentry = newentry[1:]
        if op not in '+-':
            syslog(LOG_ERR, f"parse: invalid operator found: {path}")
            return
        [user, filename] = newentry.split('@')
    return (op, user, filename)
