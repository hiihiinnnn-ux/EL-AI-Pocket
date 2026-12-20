import SwiftUI
import Foundation

private let pocketBackground = Color(red: 13/255, green: 15/255, blue: 18/255)
private let surface = Color(red: 27/255, green: 30/255, blue: 35/255)

struct PocketView: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var arabic = false
    @State private var pulse = false
    @State private var compactPreview = false
    @State private var readiness = 0
    @State private var checking = false

    private func t(_ en: String, _ ar: String) -> String { arabic ? ar : en }
    private var status: String {
        switch readiness {
        case 1: return t("Service ready", "الخدمة جاهزة")
        case 2: return t("Service not ready", "الخدمة غير جاهزة")
        case 3: return t("Connection failed", "تعذر الاتصال")
        default: return t("Not checked", "لم يتم الفحص")
        }
    }

    var body: some View {
        GeometryReader { geometry in
            let compact = compactPreview || geometry.size.width < 390
            ScrollView {
                VStack(spacing: compact ? 16 : 26) {
                    HStack {
                        Text("EL AI").font(.headline)
                        Spacer()
                        Button(arabic ? "EN" : "عربي") { arabic.toggle() }
                        Button { compactPreview.toggle() } label: {
                            Image(systemName: compactPreview ? "rectangle.expand.vertical" : "rectangle.compress.vertical")
                        }.accessibilityLabel(t("Toggle compact preview", "تبديل المعاينة المصغرة"))
                    }
                    Text("POCKET / M0").font(.caption2.monospaced()).foregroundStyle(.secondary)
                    ZStack {
                        Circle().stroke(.white.opacity(0.12), lineWidth: 1).scaleEffect(pulse ? 1.13 : 0.96)
                        Circle().fill(surface).overlay { Circle().stroke(.white.opacity(0.22), lineWidth: 1) }
                        Text("EL").font(.system(size: compact ? 30 : 44, weight: .light, design: .rounded))
                    }
                    .frame(width: compact ? 84 : 128, height: compact ? 84 : 128)
                    .accessibilityHidden(true)
                    .onAppear { animate() }
                    .onChange(of: reduceMotion) { _, _ in animate() }
                    Text(t("Intelligence in your pocket.", "الذكاء في جيبك."))
                        .font(compact ? .title3 : .largeTitle).fontWeight(.medium).multilineTextAlignment(.center)
                    Text(t("Native interface preview. Chat is available in the browser.", "معاينة للواجهة الأصلية. المحادثة متاحة في المتصفح."))
                        .font(.footnote).foregroundStyle(.secondary).multilineTextAlignment(.center)
                    VStack(spacing: 12) {
                        Link(destination: URL(string: "https://elsai.space")!) {
                            Label(t("Open EL.ai", "افتح EL.ai"), systemImage: "arrow.up.right")
                                .frame(maxWidth: .infinity).padding(14)
                        }.buttonStyle(.borderedProminent).tint(.white).foregroundStyle(.black)
                        Button { Task { await check() } } label: {
                            HStack {
                                Text(t("Check service", "فحص الخدمة"))
                                Spacer()
                                if checking { ProgressView() } else { Image(systemName: "arrow.clockwise") }
                            }
                        }.disabled(checking)
                        Text(status).font(.caption).foregroundStyle(.secondary)
                    }.padding(16).background(surface, in: RoundedRectangle(cornerRadius: 24))
                    Text(t("Founded by Eng. Ali Raed", "تأسيس المهندس علي رائد"))
                        .font(.caption2).foregroundStyle(.secondary)
                }
                .padding(20)
                .frame(maxWidth: compact ? 320 : 520)
                .frame(maxWidth: .infinity, minHeight: geometry.size.height)
            }.defaultScrollAnchor(.center)
        }
        .background(pocketBackground.ignoresSafeArea())
        .environment(\.layoutDirection, arabic ? .rightToLeft : .leftToRight)
        .tint(.white)
    }

    private func animate() {
        if reduceMotion { withAnimation(nil) { pulse = false } }
        else { pulse = false; withAnimation(.easeInOut(duration: 1.2).repeatForever(autoreverses: true)) { pulse = true } }
    }

    @MainActor private func check() async {
        guard !checking else { return }
        checking = true
        defer { checking = false }
        var request = URLRequest(url: URL(string: "https://elsai.space/api/health")!)
        request.timeoutInterval = 10
        do {
            let session = URLSession(configuration: .ephemeral)
            defer { session.finishTasksAndInvalidate() }
            let (_, response) = try await session.data(for: request)
            readiness = (response as? HTTPURLResponse)?.statusCode == 200 ? 1 : 2
        } catch { readiness = 3 }
    }
}
