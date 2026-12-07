import UIKit
import Shared

// Gostiteljska aplikacija za iPhone: prikaže skupni vmesnik (Compose Multiplatform, modul shared/).
// Vsa logika in vsi zasloni so v Kotlinu – tukaj je samo okno, barva zgornje vrstice in prižgan zaslon.

final class HostController: UIViewController {
    private var dark = false

    // ura in baterija v zgornji vrstici sledita temi aplikacije (svetla / temna)
    override var preferredStatusBarStyle: UIStatusBarStyle { dark ? .lightContent : .darkContent }

    override func viewDidLoad() {
        super.viewDidLoad()
        let child = MainViewControllerKt.MainViewController(onDarkChange: { [weak self] isDark in
            guard let self = self else { return }
            self.dark = isDark.boolValue
            self.setNeedsStatusBarAppearanceUpdate()
        })
        addChild(child)
        child.view.frame = view.bounds
        child.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(child.view)
        child.didMove(toParent: self)
    }
}

@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    var window: UIWindow?

    func application(_ application: UIApplication,
                     didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
        let w = UIWindow(frame: UIScreen.main.bounds)
        w.rootViewController = HostController()
        w.makeKeyAndVisible()
        window = w
        // zaslon ostane prižgan, dokler je aplikacija odprta (vožnja, meritve) – kot na Androidu
        application.isIdleTimerDisabled = true
        return true
    }
}
