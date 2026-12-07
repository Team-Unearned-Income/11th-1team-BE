package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.AppVersionServiceImpl;
import org.example.knockin.meta.service.impl.AuthEmailServiceImpl;
import org.example.knockin.meta.service.impl.FaqServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MetaBackOfficeEventListener {
    private final FaqServiceImpl faqService;
    private final AppVersionServiceImpl appVersionService;
    private final AuthEmailServiceImpl authEmailService;

    @EventListener
    public void handle(MetaBackOfficeEvents.SaveFaq event) {
        event.complete(faqService.saveFaq(event.getRequest(), event.getMemberId()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.ModifyFaq event) {
        event.complete(faqService.modifyFaq(event.getRequest(), event.getMemberId()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.DeleteFaq event) {
        event.complete(faqService.deleteFaq(event.getId(), event.getMemberId()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.FindFaqList event) {
        event.complete(faqService.findFaqList(event.getPageable()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.FindFaq event) {
        event.complete(faqService.findFaq(event.getId()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.FindAppVersion event) {
        event.complete(appVersionService.findAppVersion(event.getPageable()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.FindAppIosVersion event) {
        event.complete(appVersionService.findAppIosVersion(event.getPageable()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.FindAppAndroidVersion event) {
        event.complete(appVersionService.findAppAndroidVersion(event.getPageable()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.SaveAppVersion event) {
        event.complete(appVersionService.saveAppVersion(event.getRequest()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.ModifyAppVersion event) {
        event.complete(appVersionService.modifyAppVersion(event.getRequest()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.FindAuthEmailList event) {
        event.complete(authEmailService.findAuthEmailList());
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.SaveAuthEmail event) {
        event.complete(authEmailService.saveAuthEmail(event.getRequest()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.ModifyAuthEmail event) {
        event.complete(authEmailService.modifyAuthEmail(event.getRequest()));
    }

    @EventListener
    public void handle(MetaBackOfficeEvents.DeleteAuthEmail event) {
        event.complete(authEmailService.deleteAuthEmail(event.getId()));
    }
}
