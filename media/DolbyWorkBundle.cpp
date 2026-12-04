// SPDX-License-Identifier: Apache-2.0

#include <codec2/hidl/1.0/types.h>

namespace android::hardware::media::c2::V1_0::utils {

// The .307 client imports objcpy with the old, non-templated sender name.
// Its DefaultBufferPoolSender is provided by the platform HIDL library.
bool copyLegacyWorkBundle(WorkBundle* dest, const std::list<std::unique_ptr<C2Work>>& work,
                          BufferPoolSender* sender)
        asm("_ZN7android8hardware5media2c24V1_05utils6objcpyEPNS3_10WorkBundleE"
            "RKNSt3__14listINS7_10unique_ptrI6C2WorkNS7_14default_deleteISA_EEEE"
            "NS7_9allocatorISD_EEEEPNS4_16BufferPoolSenderE");

bool copyLegacyWorkBundle(WorkBundle* dest, const std::list<std::unique_ptr<C2Work>>& work,
                          BufferPoolSender* sender) {
    return objcpy(dest, work, sender);
}

}  // namespace android::hardware::media::c2::V1_0::utils
