//go:build darwin && cgo

// The program's own window on macOS: an NSWindow with a WKWebView showing the tool's page, a menu bar (quit, edit)
// and a guard that keeps the window open while a format or write runs.
#import <Cocoa/Cocoa.h>
#import <WebKit/WebKit.h>

extern int goCanQuit(void);
extern int goIsKorean(void);

@interface VNDelegate : NSObject <NSApplicationDelegate, NSWindowDelegate>
@property(strong) NSWindow *window;
@property BOOL quitting;
@end

@implementation VNDelegate
- (void)busy {
    NSAlert *a = [NSAlert new];
    a.messageText = (goIsKorean() ? @"작업 중입니다" : @"Job in progress");
    a.informativeText = (goIsKorean() ? @"포맷이나 쓰기가 끝난 뒤에 닫으세요. 도중에 끝내면 USB가 망가질 수 있습니다." : @"Wait for formatting or writing to finish. Closing now may damage the USB drive.");
    [a beginSheetModalForWindow:self.window completionHandler:nil];
}
- (BOOL)applicationShouldTerminateAfterLastWindowClosed:(NSApplication *)app { return YES; }
- (NSApplicationTerminateReply)applicationShouldTerminate:(NSApplication *)app {
    if (self.quitting || goCanQuit()) return NSTerminateNow;
    [self busy];
    return NSTerminateCancel;
}
- (BOOL)windowShouldClose:(NSWindow *)w {
    if (goCanQuit()) return YES;
    [self busy];
    return NO;
}
@end

static VNDelegate *delegate;

static void addMenu(NSApplication *app) {
    NSMenu *bar = [NSMenu new];
    NSMenuItem *appItem = [NSMenuItem new];
    [bar addItem:appItem];
    NSMenu *appMenu = [NSMenu new];
    [appMenu addItemWithTitle:(goIsKorean() ? @"REVIA USB 가리기" : @"Hide REVIA USB") action:@selector(hide:) keyEquivalent:@"h"];
    [appMenu addItem:[NSMenuItem separatorItem]];
    [appMenu addItemWithTitle:(goIsKorean() ? @"REVIA USB 종료" : @"Quit REVIA USB") action:@selector(terminate:) keyEquivalent:@"q"];
    appItem.submenu = appMenu;
    NSMenuItem *editItem = [NSMenuItem new];
    [bar addItem:editItem];
    NSMenu *edit = [[NSMenu alloc] initWithTitle:(goIsKorean() ? @"편집" : @"Edit")];
    [edit addItemWithTitle:(goIsKorean() ? @"실행 취소" : @"Undo") action:@selector(undo:) keyEquivalent:@"z"];
    [edit addItem:[NSMenuItem separatorItem]];
    [edit addItemWithTitle:(goIsKorean() ? @"오려두기" : @"Cut") action:@selector(cut:) keyEquivalent:@"x"];
    [edit addItemWithTitle:(goIsKorean() ? @"복사하기" : @"Copy") action:@selector(copy:) keyEquivalent:@"c"];
    [edit addItemWithTitle:(goIsKorean() ? @"붙여넣기" : @"Paste") action:@selector(paste:) keyEquivalent:@"v"];
    [edit addItemWithTitle:(goIsKorean() ? @"전체 선택" : @"Select All") action:@selector(selectAll:) keyEquivalent:@"a"];
    editItem.submenu = edit;
    NSMenuItem *winItem = [NSMenuItem new];
    [bar addItem:winItem];
    NSMenu *win = [[NSMenu alloc] initWithTitle:(goIsKorean() ? @"윈도우" : @"Window")];
    [win addItemWithTitle:(goIsKorean() ? @"최소화" : @"Minimize") action:@selector(performMiniaturize:) keyEquivalent:@"m"];
    [win addItemWithTitle:(goIsKorean() ? @"닫기" : @"Close") action:@selector(performClose:) keyEquivalent:@"w"];
    winItem.submenu = win;
    app.mainMenu = bar;
}

void vnRunWindow(const char *url, const char *title) {
    @autoreleasepool {
        NSApplication *app = [NSApplication sharedApplication];
        [app setActivationPolicy:NSApplicationActivationPolicyRegular];
        delegate = [VNDelegate new];
        app.delegate = delegate;
        addMenu(app);
        NSRect frame = NSMakeRect(0, 0, 820, 760);
        NSWindow *w = [[NSWindow alloc] initWithContentRect:frame
                                                  styleMask:NSWindowStyleMaskTitled | NSWindowStyleMaskClosable |
                                                            NSWindowStyleMaskMiniaturizable | NSWindowStyleMaskResizable
                                                    backing:NSBackingStoreBuffered
                                                      defer:NO];
        w.title = [NSString stringWithUTF8String:title];
        w.minSize = NSMakeSize(520, 480);
        w.releasedWhenClosed = NO;
        w.delegate = delegate;
        delegate.window = w;
        WKWebViewConfiguration *cfg = [WKWebViewConfiguration new];
        cfg.websiteDataStore = [WKWebsiteDataStore nonPersistentDataStore];
        WKWebView *web = [[WKWebView alloc] initWithFrame:frame configuration:cfg];
        web.autoresizingMask = NSViewWidthSizable | NSViewHeightSizable;
        w.contentView = web;
        [web loadRequest:[NSURLRequest requestWithURL:[NSURL URLWithString:[NSString stringWithUTF8String:url]]]];
        [w center];
        [w makeKeyAndOrderFront:nil];
        [app activateIgnoringOtherApps:YES];
        [app run];
    }
}

void vnQuit(void) {
    dispatch_async(dispatch_get_main_queue(), ^{
        delegate.quitting = YES;
        [NSApp terminate:nil];
    });
}
