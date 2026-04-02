package org.delcom.pam_2026_ifs23020_proyek1_fe.helper

class ConstHelper {
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),
        Home(path = "home"),
        Profile(path = "profile"),
        SportEvents(path = "sport-events"),
        SportEventsAdd(path = "sport-events/add"),
        SportEventsDetail(path = "sport-events/{sportEventId}"),
        SportEventsEdit(path = "sport-events/{sportEventId}/edit"),
    }
}
